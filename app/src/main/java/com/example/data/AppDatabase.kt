package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class Converters {
  @TypeConverter fun fromWhatsAppType(value: WhatsAppType): String = value.name

  @TypeConverter
  fun toWhatsAppType(value: String): WhatsAppType =
    runCatching { WhatsAppType.valueOf(value) }.getOrDefault(WhatsAppType.WHATSAPP)

  @TypeConverter fun fromForwardChannel(value: ForwardChannel): String = value.name

  @TypeConverter
  fun toForwardChannel(value: String): ForwardChannel =
    runCatching { ForwardChannel.valueOf(value) }.getOrDefault(ForwardChannel.WHATSAPP)

  @TypeConverter fun fromRepeatMode(value: RepeatMode): String = value.name

  @TypeConverter
  fun toRepeatMode(value: String): RepeatMode =
    runCatching { RepeatMode.valueOf(value) }.getOrDefault(RepeatMode.ONCE)

  @TypeConverter fun fromScheduleStatus(value: ScheduleStatus): String = value.name

  @TypeConverter
  fun toScheduleStatus(value: String): ScheduleStatus =
    runCatching { ScheduleStatus.valueOf(value) }.getOrDefault(ScheduleStatus.PENDING)

  @TypeConverter fun fromLogStatus(value: LogStatus): String = value.name

  @TypeConverter
  fun toLogStatus(value: String): LogStatus =
    runCatching { LogStatus.valueOf(value) }.getOrDefault(LogStatus.TRIGGERED)

  @TypeConverter fun fromSmsSendStatus(value: SmsSendStatus): String = value.name

  @TypeConverter
  fun toSmsSendStatus(value: String): SmsSendStatus =
    runCatching { SmsSendStatus.valueOf(value) }.getOrDefault(SmsSendStatus.NOT_SENT)

  @TypeConverter fun fromSimSlotFilter(value: SimSlotFilter): String = value.name

  @TypeConverter
  fun toSimSlotFilter(value: String): SimSlotFilter =
    runCatching { SimSlotFilter.valueOf(value) }.getOrDefault(SimSlotFilter.ALL)
}

@Database(
  entities =
    [
      RecipientEntity::class,
      ContactGroupEntity::class,
      ContactGroupMemberCrossRef::class,
      ScheduledMessageEntity::class,
      MessageLogEntity::class,
      SmsForwardRuleEntity::class,
      IncomingSmsEntity::class,
      PendingWebhookRetryEntity::class,
      ExtensionProfileEntity::class,
      WebhookEndpointEntity::class,
      LocalAccountEntity::class,
    ],
  version = 15,
  exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
  abstract fun recipientDao(): RecipientDao

  abstract fun contactGroupDao(): ContactGroupDao

  abstract fun scheduledMessageDao(): ScheduledMessageDao

  abstract fun messageLogDao(): MessageLogDao

  abstract fun smsForwardRuleDao(): SmsForwardRuleDao

  abstract fun incomingSmsDao(): IncomingSmsDao

  abstract fun pendingWebhookRetryDao(): PendingWebhookRetryDao

  abstract fun extensionProfileDao(): ExtensionProfileDao

  abstract fun webhookEndpointDao(): WebhookEndpointDao

  abstract fun localAccountDao(): LocalAccountDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    private val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `sms_forward_rules` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `ruleName` TEXT NOT NULL,
              `recipientId` INTEGER,
              `targetName` TEXT NOT NULL,
              `targetPhone` TEXT NOT NULL,
              `appType` TEXT NOT NULL,
              `forwardToWhatsApp` INTEGER NOT NULL,
              `forwardViaSms` INTEGER NOT NULL,
              `senderFilter` TEXT NOT NULL,
              `keywordFilter` TEXT NOT NULL,
              `includeSenderHeader` INTEGER NOT NULL,
              `autoTapEnabled` INTEGER NOT NULL,
              `isEnabled` INTEGER NOT NULL,
              `forwardedCount` INTEGER NOT NULL,
              `lastForwardedAt` INTEGER,
              `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
          )
        }
      }

    private val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `incoming_sms` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `smsContentKey` TEXT NOT NULL,
              `sender` TEXT NOT NULL,
              `body` TEXT NOT NULL,
              `receivedAt` INTEGER NOT NULL,
              `targetName` TEXT NOT NULL,
              `targetPhone` TEXT NOT NULL,
              `sendStatus` TEXT NOT NULL,
              `statusDetail` TEXT NOT NULL,
              `updatedAt` INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_incoming_sms_smsContentKey` ON `incoming_sms` (`smsContentKey`)"
          )
        }
      }

    private val MIGRATION_3_4 =
      object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE `recipients` ADD COLUMN `email` TEXT NOT NULL DEFAULT ''")
          db.execSQL("ALTER TABLE `recipients` ADD COLUMN `telegramHandle` TEXT NOT NULL DEFAULT ''")

          db.execSQL(
            "ALTER TABLE `scheduled_messages` ADD COLUMN `channel` TEXT NOT NULL DEFAULT 'WHATSAPP'"
          )
          db.execSQL(
            "ALTER TABLE `scheduled_messages` ADD COLUMN `targetEmail` TEXT NOT NULL DEFAULT ''"
          )

          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `forwardViaImo` INTEGER NOT NULL DEFAULT 0"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `forwardViaTelegram` INTEGER NOT NULL DEFAULT 0"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `forwardViaMessenger` INTEGER NOT NULL DEFAULT 0"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `forwardViaViber` INTEGER NOT NULL DEFAULT 0"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `forwardViaEmail` INTEGER NOT NULL DEFAULT 0"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `targetEmail` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `telegramHandle` TEXT NOT NULL DEFAULT ''"
          )
        }
      }

    private val MIGRATION_4_5 =
      object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `whatsAppPhone` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `smsPhone` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `imoPhone` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `telegramPhone` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `messengerTarget` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `viberPhone` TEXT NOT NULL DEFAULT ''"
          )
        }
      }

    private val MIGRATION_5_6 =
      object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE `recipients` ADD COLUMN `preferredPlatform` TEXT NOT NULL DEFAULT 'WHATSAPP'"
          )
          db.execSQL(
            "ALTER TABLE `recipients` ADD COLUMN `messengerTarget` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "UPDATE `recipients` SET `preferredPlatform` = 'WHATSAPP_BUSINESS' WHERE `appType` = 'WHATSAPP_BUSINESS'"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_recipients_preferredPlatform` ON `recipients` (`preferredPlatform`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_recipients_displayName` ON `recipients` (`displayName`)"
          )
        }
      }

    private val MIGRATION_6_7 =
      object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `simSlotFilter` TEXT NOT NULL DEFAULT 'ALL'"
          )
          db.execSQL(
            "ALTER TABLE `incoming_sms` ADD COLUMN `simSlotIndex` INTEGER NOT NULL DEFAULT 0"
          )
        }
      }

    internal val MIGRATION_7_8 =
      object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `contact_groups` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `name` TEXT NOT NULL,
              `description` TEXT NOT NULL,
              `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_contact_groups_name` ON `contact_groups` (`name`)"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `contact_group_members` (
              `groupId` INTEGER NOT NULL,
              `recipientId` INTEGER NOT NULL,
              `addedAt` INTEGER NOT NULL,
              PRIMARY KEY(`groupId`, `recipientId`),
              FOREIGN KEY(`groupId`) REFERENCES `contact_groups`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
              FOREIGN KEY(`recipientId`) REFERENCES `recipients`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_contact_group_members_groupId` ON `contact_group_members` (`groupId`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_contact_group_members_recipientId` ON `contact_group_members` (`recipientId`)"
          )
          db.execSQL("ALTER TABLE `sms_forward_rules` ADD COLUMN `groupId` INTEGER")
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `groupName` TEXT NOT NULL DEFAULT ''"
          )
        }
      }

    internal val MIGRATION_8_9 =
      object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE `recipients` ADD COLUMN `webhookUrl` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `scheduled_messages` ADD COLUMN `targetWebhookUrl` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `forwardViaWebhook` INTEGER NOT NULL DEFAULT 0"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `targetWebhookUrl` TEXT NOT NULL DEFAULT ''"
          )
        }
      }

    internal val MIGRATION_9_10 =
      object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `pending_webhook_retries` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `targetName` TEXT NOT NULL,
              `webhookUrl` TEXT NOT NULL,
              `event` TEXT NOT NULL,
              `sender` TEXT NOT NULL,
              `message` TEXT NOT NULL,
              `rawBody` TEXT NOT NULL,
              `simSlot` INTEGER NOT NULL,
              `source` TEXT NOT NULL,
              `ruleName` TEXT NOT NULL,
              `originalTimestampMillis` INTEGER NOT NULL,
              `incomingSmsId` INTEGER NOT NULL,
              `scheduledMessageId` INTEGER,
              `attemptCount` INTEGER NOT NULL,
              `maxAttempts` INTEGER NOT NULL,
              `nextRetryAtMillis` INTEGER NOT NULL,
              `lastError` TEXT NOT NULL,
              `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_pending_webhook_retries_nextRetryAtMillis` ON `pending_webhook_retries` (`nextRetryAtMillis`)"
          )
        }
      }

    internal val MIGRATION_10_11 =
      object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `extension_profiles` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `profileName` TEXT NOT NULL,
              `pairingCode` TEXT NOT NULL,
              `webhookUrl` TEXT NOT NULL,
              `simSlotFilter` TEXT NOT NULL,
              `senderFilter` TEXT NOT NULL,
              `keywordFilter` TEXT NOT NULL,
              `onlyOtpMessages` INTEGER NOT NULL,
              `isEnabled` INTEGER NOT NULL,
              `forwardedCount` INTEGER NOT NULL,
              `lastForwardedAt` INTEGER,
              `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_extension_profiles_pairingCode` ON `extension_profiles` (`pairingCode`)"
          )
          db.execSQL(
            "ALTER TABLE `pending_webhook_retries` ADD COLUMN `pairingCode` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `pending_webhook_retries` ADD COLUMN `profileName` TEXT NOT NULL DEFAULT ''"
          )
        }
      }

    internal val MIGRATION_11_12 =
      object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `webhook_endpoints` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `name` TEXT NOT NULL,
              `url` TEXT NOT NULL,
              `isEnabled` INTEGER NOT NULL,
              `simSlotFilter` TEXT NOT NULL,
              `senderFilter` TEXT NOT NULL,
              `keywordFilter` TEXT NOT NULL,
              `customHeadersRaw` TEXT NOT NULL,
              `customJsonTemplate` TEXT NOT NULL,
              `useGlobalHeaders` INTEGER NOT NULL,
              `forwardedCount` INTEGER NOT NULL,
              `lastStatusCode` INTEGER NOT NULL,
              `lastStatusDetail` TEXT NOT NULL,
              `lastForwardedAt` INTEGER,
              `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_webhook_endpoints_isEnabled` ON `webhook_endpoints` (`isEnabled`)"
          )
          db.execSQL(
            "ALTER TABLE `pending_webhook_retries` ADD COLUMN `extraHeadersRaw` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `pending_webhook_retries` ADD COLUMN `customJsonTemplate` TEXT NOT NULL DEFAULT ''"
          )
        }
      }

    internal val MIGRATION_12_13 =
      object : Migration(12, 13) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE `webhook_endpoints` ADD COLUMN `pairingEnabled` INTEGER NOT NULL DEFAULT 0"
          )
          db.execSQL(
            "ALTER TABLE `webhook_endpoints` ADD COLUMN `pairingNumber` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `webhook_endpoints` ADD COLUMN `onlyOtpMessages` INTEGER NOT NULL DEFAULT 0"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `webhookPairingEnabled` INTEGER NOT NULL DEFAULT 0"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `webhookPairingNumber` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `sms_forward_rules` ADD COLUMN `webhookOnlyOtp` INTEGER NOT NULL DEFAULT 0"
          )
        }
      }

    internal val MIGRATION_13_14 =
      object : Migration(13, 14) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `local_accounts` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `emailNormalized` TEXT NOT NULL,
              `displayName` TEXT NOT NULL,
              `passwordHash` TEXT NOT NULL,
              `passwordSalt` TEXT NOT NULL,
              `recoveryQuestionIndex` INTEGER NOT NULL,
              `recoveryAnswerHash` TEXT NOT NULL,
              `recoveryAnswerSalt` TEXT NOT NULL,
              `failedAttempts` INTEGER NOT NULL,
              `lockedUntilMillis` INTEGER NOT NULL,
              `createdAt` INTEGER NOT NULL,
              `updatedAt` INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_local_accounts_emailNormalized` ON `local_accounts` (`emailNormalized`)"
          )
        }
      }

    internal val MIGRATION_14_15 =
      object : Migration(14, 15) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE `scheduled_messages` ADD COLUMN `channelsCsv` TEXT NOT NULL DEFAULT ''"
          )
        }
      }

    fun getInstance(context: Context): AppDatabase {
      val safeContext = context.applicationContext ?: context
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                safeContext,
                AppDatabase::class.java,
                "barta_auto_db",
              )
              .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
                MIGRATION_7_8,
                MIGRATION_8_9,
                MIGRATION_9_10,
                MIGRATION_10_11,
                MIGRATION_11_12,
                MIGRATION_12_13,
                MIGRATION_13_14,
                MIGRATION_14_15,
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
