package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipientDao {
  @Query("SELECT * FROM recipients ORDER BY displayName ASC")
  fun observeAll(): Flow<List<RecipientEntity>>

  @Query("SELECT * FROM recipients WHERE preferredPlatform = :platform ORDER BY displayName ASC")
  fun observeByPlatform(platform: ForwardChannel): Flow<List<RecipientEntity>>

  @Query(
    """
    SELECT * FROM recipients
    WHERE displayName LIKE '%' || :query || '%'
       OR phoneDigits LIKE '%' || :query || '%'
       OR email LIKE '%' || :query || '%'
       OR telegramHandle LIKE '%' || :query || '%'
       OR messengerTarget LIKE '%' || :query || '%'
    ORDER BY displayName ASC
    """
  )
  fun searchContacts(query: String): Flow<List<RecipientEntity>>

  @Query("SELECT * FROM recipients WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): RecipientEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(recipient: RecipientEntity): Long

  @Update suspend fun update(recipient: RecipientEntity)

  @Delete suspend fun delete(recipient: RecipientEntity)

  @Query("DELETE FROM recipients WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Dao
interface ScheduledMessageDao {
  @Query("SELECT * FROM scheduled_messages ORDER BY isEnabled DESC, scheduledTimeMillis ASC")
  fun observeAll(): Flow<List<ScheduledMessageEntity>>

  @Query("SELECT * FROM scheduled_messages WHERE isEnabled = 1")
  suspend fun getAllEnabled(): List<ScheduledMessageEntity>

  @Query("SELECT * FROM scheduled_messages WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): ScheduledMessageEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(message: ScheduledMessageEntity): Long

  @Update suspend fun update(message: ScheduledMessageEntity)

  @Query("DELETE FROM scheduled_messages WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Dao
interface MessageLogDao {
  @Query("SELECT * FROM message_logs ORDER BY timestamp DESC LIMIT 100")
  fun observeRecent(): Flow<List<MessageLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(log: MessageLogEntity): Long

  @Query("DELETE FROM message_logs")
  suspend fun clearAll()
}

@Dao
interface SmsForwardRuleDao {
  @Query("SELECT * FROM sms_forward_rules ORDER BY isEnabled DESC, createdAt DESC")
  fun observeAll(): Flow<List<SmsForwardRuleEntity>>

  @Query("SELECT * FROM sms_forward_rules WHERE isEnabled = 1")
  suspend fun getAllEnabled(): List<SmsForwardRuleEntity>

  @Query("SELECT * FROM sms_forward_rules WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): SmsForwardRuleEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(rule: SmsForwardRuleEntity): Long

  @Update suspend fun update(rule: SmsForwardRuleEntity)

  @Query("DELETE FROM sms_forward_rules WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query(
    "UPDATE sms_forward_rules SET forwardedCount = forwardedCount + 1, lastForwardedAt = :timestamp WHERE id = :id"
  )
  suspend fun markForwarded(id: Long, timestamp: Long)

  @Query("UPDATE sms_forward_rules SET groupName = :groupName WHERE groupId = :groupId")
  suspend fun updateGroupName(groupId: Long, groupName: String)

  @Query(
    "UPDATE sms_forward_rules SET isEnabled = 0, groupId = NULL, groupName = '' WHERE groupId = :groupId"
  )
  suspend fun clearGroupReference(groupId: Long)
}

@Dao
interface ContactGroupDao {
  @Query("SELECT * FROM contact_groups ORDER BY name ASC")
  fun observeAll(): Flow<List<ContactGroupEntity>>

  @Query("SELECT * FROM contact_group_members")
  fun observeAllMemberships(): Flow<List<ContactGroupMemberCrossRef>>

  @Transaction
  @Query("SELECT * FROM contact_groups ORDER BY name ASC")
  fun observeGroupsWithRecipients(): Flow<List<ContactGroupWithRecipients>>

  @Query("SELECT * FROM contact_groups WHERE id = :id LIMIT 1")
  suspend fun getGroupById(id: Long): ContactGroupEntity?

  @Query("SELECT * FROM contact_groups WHERE LOWER(name) = LOWER(:name) LIMIT 1")
  suspend fun getGroupByName(name: String): ContactGroupEntity?

  @Query(
    """
    SELECT r.* FROM recipients r
    INNER JOIN contact_group_members m ON r.id = m.recipientId
    WHERE m.groupId = :groupId
    ORDER BY r.displayName ASC
    """
  )
  suspend fun getRecipientsForGroup(groupId: Long): List<RecipientEntity>

  @Query("SELECT groupId FROM contact_group_members WHERE recipientId = :recipientId")
  suspend fun getGroupIdsForRecipient(recipientId: Long): List<Long>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertGroup(group: ContactGroupEntity): Long

  @Update suspend fun updateGroup(group: ContactGroupEntity)

  @Query("DELETE FROM contact_groups WHERE id = :id")
  suspend fun deleteGroupById(id: Long)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertMembers(refs: List<ContactGroupMemberCrossRef>)

  @Query("DELETE FROM contact_group_members WHERE groupId = :groupId")
  suspend fun deleteMembersForGroup(groupId: Long)

  @Query("DELETE FROM contact_group_members WHERE recipientId = :recipientId")
  suspend fun deleteMembersForRecipient(recipientId: Long)

  @Transaction
  suspend fun replaceGroupMembers(groupId: Long, recipientIds: Set<Long>) {
    deleteMembersForGroup(groupId)
    if (recipientIds.isNotEmpty()) {
      insertMembers(recipientIds.map { ContactGroupMemberCrossRef(groupId = groupId, recipientId = it) })
    }
  }

  @Transaction
  suspend fun replaceRecipientGroups(recipientId: Long, groupIds: Set<Long>) {
    deleteMembersForRecipient(recipientId)
    if (groupIds.isNotEmpty()) {
      insertMembers(groupIds.map { ContactGroupMemberCrossRef(groupId = it, recipientId = recipientId) })
    }
  }
}

@Dao
interface IncomingSmsDao {
  @Query("SELECT * FROM incoming_sms ORDER BY receivedAt DESC LIMIT 100")
  fun observeRecent(): Flow<List<IncomingSmsEntity>>

  @Query("SELECT * FROM incoming_sms WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): IncomingSmsEntity?

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertIgnore(sms: IncomingSmsEntity): Long

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertIgnoreAll(items: List<IncomingSmsEntity>)

  @Query(
    "UPDATE incoming_sms SET sendStatus = :status, statusDetail = :detail, targetName = :targetName, targetPhone = :targetPhone, updatedAt = :updatedAt WHERE id = :id"
  )
  suspend fun updateStatus(
    id: Long,
    status: SmsSendStatus,
    detail: String,
    targetName: String,
    targetPhone: String,
    updatedAt: Long,
  )

  @Query("DELETE FROM incoming_sms")
  suspend fun clearAll()
}

@Dao
interface PendingWebhookRetryDao {
  @Query("SELECT * FROM pending_webhook_retries ORDER BY nextRetryAtMillis ASC")
  fun observeAll(): Flow<List<PendingWebhookRetryEntity>>

  @Query("SELECT * FROM pending_webhook_retries ORDER BY nextRetryAtMillis ASC")
  suspend fun getAll(): List<PendingWebhookRetryEntity>

  @Query(
    "SELECT * FROM pending_webhook_retries WHERE nextRetryAtMillis <= :nowMillis ORDER BY nextRetryAtMillis ASC"
  )
  suspend fun getDueRetries(nowMillis: Long): List<PendingWebhookRetryEntity>

  @Query("SELECT MIN(nextRetryAtMillis) FROM pending_webhook_retries")
  suspend fun getEarliestNextRetryTime(): Long?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(retry: PendingWebhookRetryEntity): Long

  @Update suspend fun update(retry: PendingWebhookRetryEntity)

  @Query("DELETE FROM pending_webhook_retries WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM pending_webhook_retries")
  suspend fun clearAll()
}

@Dao
interface ExtensionProfileDao {
  @Query("SELECT * FROM extension_profiles ORDER BY isEnabled DESC, createdAt DESC")
  fun observeAll(): Flow<List<ExtensionProfileEntity>>

  @Query("SELECT * FROM extension_profiles WHERE isEnabled = 1 ORDER BY createdAt ASC")
  suspend fun getAllEnabled(): List<ExtensionProfileEntity>

  @Query("SELECT * FROM extension_profiles WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): ExtensionProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(profile: ExtensionProfileEntity): Long

  @Update suspend fun update(profile: ExtensionProfileEntity)

  @Query("DELETE FROM extension_profiles WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query(
    "UPDATE extension_profiles SET forwardedCount = forwardedCount + 1, lastForwardedAt = :timestamp WHERE id = :id"
  )
  suspend fun markForwarded(id: Long, timestamp: Long)
}

@Dao
interface WebhookEndpointDao {
  @Query("SELECT * FROM webhook_endpoints ORDER BY isEnabled DESC, createdAt DESC")
  fun observeAll(): Flow<List<WebhookEndpointEntity>>

  @Query("SELECT * FROM webhook_endpoints WHERE isEnabled = 1 ORDER BY createdAt ASC")
  suspend fun getAllEnabled(): List<WebhookEndpointEntity>

  @Query("SELECT * FROM webhook_endpoints WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): WebhookEndpointEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(endpoint: WebhookEndpointEntity): Long

  @Update suspend fun update(endpoint: WebhookEndpointEntity)

  @Query("DELETE FROM webhook_endpoints WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query(
    """
    UPDATE webhook_endpoints
    SET forwardedCount = forwardedCount + CASE WHEN :incrementCount = 1 THEN 1 ELSE 0 END,
        lastStatusCode = :statusCode,
        lastStatusDetail = :statusDetail,
        lastForwardedAt = :timestamp
    WHERE id = :id
    """
  )
  suspend fun recordDelivery(
    id: Long,
    statusCode: Int,
    statusDetail: String,
    timestamp: Long,
    incrementCount: Int,
  )
}

@Dao
interface LocalAccountDao {
  @Query("SELECT * FROM local_accounts WHERE emailNormalized = :emailNormalized LIMIT 1")
  suspend fun findByEmail(emailNormalized: String): LocalAccountEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insert(account: LocalAccountEntity): Long

  @Update suspend fun update(account: LocalAccountEntity)

  @Query("SELECT COUNT(*) FROM local_accounts")
  suspend fun countAccounts(): Int
}

