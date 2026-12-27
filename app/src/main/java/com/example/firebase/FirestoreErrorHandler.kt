package com.example.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val wireName: String) {
  CREATE("create"),
  UPDATE("update"),
  DELETE("delete"),
  LIST("list"),
  GET("get"),
  WRITE("write"),
}

private const val TAG = "FirestoreError"

fun handleFirestoreError(
  exception: Exception,
  operationType: OperationType,
  path: String?,
) {
  val currentUser =
    try {
      Firebase.auth.currentUser
    } catch (_: Exception) {
      null
    }

  val providerArray = JSONArray()
  currentUser?.providerData?.forEach { info ->
    val providerObj = JSONObject()
    providerObj.put("providerId", info.providerId)
    providerObj.put("displayName", info.displayName ?: JSONObject.NULL)
    providerObj.put("email", info.email ?: JSONObject.NULL)
    providerObj.put("photoUrl", info.photoUrl?.toString() ?: JSONObject.NULL)
    providerArray.put(providerObj)
  }

  val authInfo = JSONObject().apply {
    put("userId", currentUser?.uid ?: JSONObject.NULL)
    put("email", currentUser?.email ?: JSONObject.NULL)
    put("emailVerified", currentUser?.isEmailVerified ?: false)
    put("isAnonymous", currentUser?.isAnonymous ?: false)
    put("providerInfo", providerArray)
  }

  val payload = JSONObject().apply {
    put("error", exception.message ?: exception.javaClass.simpleName)
    put("operationType", operationType.wireName)
    put("path", path ?: JSONObject.NULL)
    put("authInfo", authInfo)
  }

  Log.e(TAG, "Firestore Error: $payload", exception)
}
