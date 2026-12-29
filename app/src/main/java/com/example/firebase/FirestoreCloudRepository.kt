package com.example.firebase

import android.content.Context
import com.example.R
import com.example.data.ExtensionProfileEntity
import com.example.data.RecipientEntity
import com.example.data.SmsForwardRuleEntity
import com.example.data.WebhookEndpointEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class CloudBackupSummary(
  val rulesCount: Int,
  val profilesCount: Int,
  val contactsCount: Int,
  val webhookEndpointsCount: Int = 0,
)

data class CloudRestorePayload(
  val profile: UserCloudProfile?,
  val rules: List<CloudSmsRule>,
  val profiles: List<CloudExtensionProfile>,
  val contacts: List<CloudContact>,
  val webhookEndpoints: List<CloudWebhookEndpoint> = emptyList(),
)

class FirestoreCloudRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireAuthorizedUid(expectedUserId: String): String {
    val currentUid =
      auth.currentUser?.uid
        ?: error("User must be signed in with Google before accessing cloud data.")
    check(currentUid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
    return currentUid
  }

  private fun userDoc(userId: String) = db.collection("users").document(userId)

  private fun rulesCollection(userId: String) = userDoc(userId).collection("cloud_rules")

  private fun profilesCollection(userId: String) = userDoc(userId).collection("extension_profiles")

  private fun contactsCollection(userId: String) = userDoc(userId).collection("cloud_contacts")

  private fun webhookEndpointsCollection(userId: String) =
    userDoc(userId).collection("webhook_endpoints")

  fun observeUserProfile(userId: String): Flow<UserCloudProfile?> =
    userDoc(userId)
      .snapshots()
      .map { snap ->
        if (snap.exists()) {
          snap.toObject(
            UserCloudProfile::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        } else {
          null
        }
      }

  fun observeCloudRules(userId: String): Flow<List<CloudSmsRule>> =
    rulesCollection(userId)
      .snapshots()
      .map { snap ->
        snap.toObjects(
          CloudSmsRule::class.java,
          DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
        )
      }

  fun observeCloudProfiles(userId: String): Flow<List<CloudExtensionProfile>> =
    profilesCollection(userId)
      .snapshots()
      .map { snap ->
        snap.toObjects(
          CloudExtensionProfile::class.java,
          DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
        )
      }

  fun observeCloudContacts(userId: String): Flow<List<CloudContact>> =
    contactsCollection(userId)
      .snapshots()
      .map { snap ->
        snap.toObjects(
          CloudContact::class.java,
          DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
        )
      }

  fun observeCloudWebhookEndpoints(userId: String): Flow<List<CloudWebhookEndpoint>> =
    webhookEndpointsCollection(userId)
      .snapshots()
      .map { snap ->
        snap.toObjects(
          CloudWebhookEndpoint::class.java,
          DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
        )
      }

  suspend fun saveUserProfile(
    userId: String,
    profile: UserCloudProfile,
  ): Result<Unit> =
    try {
      val uid = requireAuthorizedUid(userId)
      val ref = userDoc(uid)
      val existing = ref.get().await()
      if (existing.exists()) {
        ref.update(profile.toUpdateMap()).await()
      } else {
        ref.set(profile.toCreateMap(uid)).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, "users/$userId")
      Result.failure(e)
    }

  suspend fun backupAllToCloud(
    userId: String,
    profile: UserCloudProfile,
    rules: List<SmsForwardRuleEntity>,
    extensionProfiles: List<ExtensionProfileEntity>,
    contacts: List<RecipientEntity>,
    webhookEndpoints: List<WebhookEndpointEntity> = emptyList(),
  ): Result<CloudBackupSummary> =
    try {
      val uid = requireAuthorizedUid(userId)

      // 1. Upsert user profile (preserving immutable createdAt on updates)
      val userRef = userDoc(uid)
      if (userRef.get().await().exists()) {
        userRef.update(profile.toUpdateMap()).await()
      } else {
        userRef.set(profile.toCreateMap(uid)).await()
      }

      // 2. Sync SMS Rules
      val existingRuleIds = rulesCollection(uid).get().await().documents.map { it.id }.toSet()
      val targetRuleIds = mutableSetOf<String>()
      for (rule in rules) {
        val docId = "rule_${rule.id}"
        targetRuleIds.add(docId)
        val cloudRule = rule.toCloudRule(uid)
        val ref = rulesCollection(uid).document(docId)
        if (docId in existingRuleIds) {
          ref.update(cloudRule.toUpdateMap()).await()
        } else {
          ref.set(cloudRule.toCreateMap(uid)).await()
        }
      }
      for (staleId in existingRuleIds - targetRuleIds) {
        rulesCollection(uid).document(staleId).delete().await()
      }

      // 3. Sync Extension Profiles
      val existingProfileIds = profilesCollection(uid).get().await().documents.map { it.id }.toSet()
      val targetProfileIds = mutableSetOf<String>()
      for (extProfile in extensionProfiles) {
        val docId = "profile_${extProfile.id}"
        targetProfileIds.add(docId)
        val cloudProfile = extProfile.toCloudProfile(uid)
        val ref = profilesCollection(uid).document(docId)
        if (docId in existingProfileIds) {
          ref.update(cloudProfile.toUpdateMap()).await()
        } else {
          ref.set(cloudProfile.toCreateMap(uid)).await()
        }
      }
      for (staleId in existingProfileIds - targetProfileIds) {
        profilesCollection(uid).document(staleId).delete().await()
      }

      // 4. Sync Webhook Endpoints
      val existingWebhookIds =
        webhookEndpointsCollection(uid).get().await().documents.map { it.id }.toSet()
      val targetWebhookIds = mutableSetOf<String>()
      for (endpoint in webhookEndpoints) {
        val docId = "webhook_${endpoint.id}"
        targetWebhookIds.add(docId)
        val cloudEndpoint = endpoint.toCloudEndpoint(uid)
        val ref = webhookEndpointsCollection(uid).document(docId)
        if (docId in existingWebhookIds) {
          ref.update(cloudEndpoint.toUpdateMap()).await()
        } else {
          ref.set(cloudEndpoint.toCreateMap(uid)).await()
        }
      }
      for (staleId in existingWebhookIds - targetWebhookIds) {
        webhookEndpointsCollection(uid).document(staleId).delete().await()
      }

      // 5. Sync Contacts
      val existingContactIds = contactsCollection(uid).get().await().documents.map { it.id }.toSet()
      val targetContactIds = mutableSetOf<String>()
      for (contact in contacts) {
        val docId = "contact_${contact.id}"
        targetContactIds.add(docId)
        val cloudContact = contact.toCloudContact(uid)
        val ref = contactsCollection(uid).document(docId)
        if (docId in existingContactIds) {
          ref.update(cloudContact.toUpdateMap()).await()
        } else {
          ref.set(cloudContact.toCreateMap(uid)).await()
        }
      }
      for (staleId in existingContactIds - targetContactIds) {
        contactsCollection(uid).document(staleId).delete().await()
      }

      Result.success(
        CloudBackupSummary(
          rulesCount = rules.size,
          profilesCount = extensionProfiles.size,
          contactsCount = contacts.size,
          webhookEndpointsCount = webhookEndpoints.size,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, "users/$userId")
      Result.failure(e)
    }

  suspend fun fetchAllFromCloud(userId: String): Result<CloudRestorePayload> =
    try {
      val uid = requireAuthorizedUid(userId)
      val profileSnap = userDoc(uid).get().await()
      val profile =
        if (profileSnap.exists()) {
          profileSnap.toObject(
            UserCloudProfile::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        } else {
          null
        }
      val rules =
        rulesCollection(uid)
          .get()
          .await()
          .toObjects(
            CloudSmsRule::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
      val profiles =
        profilesCollection(uid)
          .get()
          .await()
          .toObjects(
            CloudExtensionProfile::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
      val webhookEndpoints =
        webhookEndpointsCollection(uid)
          .get()
          .await()
          .toObjects(
            CloudWebhookEndpoint::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
      val contacts =
        contactsCollection(uid)
          .get()
          .await()
          .toObjects(
            CloudContact::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )

      Result.success(
        CloudRestorePayload(
          profile = profile,
          rules = rules,
          profiles = profiles,
          contacts = contacts,
          webhookEndpoints = webhookEndpoints,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, "users/$userId")
      Result.failure(e)
    }
}
