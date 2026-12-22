package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.domain.encryption.EcPreKey
import com.cendrite.domain.encryption.IdentityCache
import com.cendrite.domain.encryption.IdentityKeys
import com.cendrite.domain.encryption.KyberPreKey
import com.cendrite.domain.encryption.PinnedAccountKey
import com.cendrite.domain.encryption.SessionRecord
import com.cendrite.domain.encryption.SignedPreKey
import com.cendrite.infrastructure.interfaces.IProtocolStore
import com.cendrite.infrastructure.persistence.CendriteDatabase
import com.cendrite.infrastructure.persistence.mappers.toDomain
import javax.inject.Inject

internal class ProtocolStore @Inject constructor(
    private val database: CendriteDatabase,
) : IProtocolStore {
    override fun createKeyBundle(
        identityKeys: IdentityKeys,
        signedPreKey: SignedPreKey,
        ecPreKeys: List<EcPreKey>,
        kyberPreKey: KyberPreKey,
    ) {
        database.transaction {
            database.identityKeysQueries.save(
                id = identityKeys.id,
                registration_id = identityKeys.registrationId,
                identity_key_public = identityKeys.identityKeyPublic,
                identity_key_private = identityKeys.identityKeyPrivate,
            )
            storeSignedPreKey(signedPreKey)
            storePreKeys(ecPreKeys)
            storeKyberPreKey(kyberPreKey)
        }
    }

    override fun getRegistrationId(): Long = getIdentityKeyPair().registrationId

    override fun getIdentityKeyPair(): IdentityKeys =
        database.identityKeysQueries.get().executeAsOneOrNull()?.toDomain() ?: error("No identity keys found")

    override fun getSignedPreKey(keyId: Long): SignedPreKey? =
        database.signedPreKeyQueries.get(keyId).executeAsOneOrNull()?.toDomain()

    override fun storeSignedPreKey(signedPreKey: SignedPreKey) {
        database.signedPreKeyQueries.save(
            key_id = signedPreKey.keyId,
            public_key = signedPreKey.publicKey,
            private_key = signedPreKey.privateKey,
            signature = signedPreKey.signature,
            created_at = signedPreKey.createdAt.toEpochMilli(),
        )
    }

    override fun getPreKey(id: Long): EcPreKey? = database.ecPreKeyQueries.get(id).executeAsOneOrNull()?.toDomain()

    override fun getMaxPreKeyId(): Long? = database.ecPreKeyQueries.getMaxId().executeAsOne().MAX

    override fun storePreKeys(preKeys: List<EcPreKey>) {
        database.transaction {
            preKeys.forEach {
                database.ecPreKeyQueries.save(id = it.id, public_key = it.publicKey, private_key = it.privateKey)
            }
        }
    }

    override fun deletePreKey(id: Long) {
        database.ecPreKeyQueries.delete(id)
    }

    override fun getKyberPreKey(id: Long): KyberPreKey? =
        database.kyberPreKeyQueries.get(id).executeAsOneOrNull()?.toDomain()

    override fun storeKyberPreKey(kyberPreKey: KyberPreKey) {
        database.kyberPreKeyQueries.save(kyberPreKey.id, kyberPreKey.record)
    }

    override fun getSession(encodedAddress: String): SessionRecord? =
        database.sessionRecordQueries.get(encodedAddress).executeAsOneOrNull()?.toDomain()

    override fun storeSession(session: SessionRecord) {
        database.sessionRecordQueries.save(session.encodedAddress, session.record)
    }

    override fun getIdentityCache(encodedAddress: String): IdentityCache? =
        database.identityCacheQueries.get(encodedAddress).executeAsOneOrNull()?.toDomain()

    override fun saveIdentity(identity: IdentityCache) {
        database.identityCacheQueries.save(
            encoded_address = identity.encodedAddress,
            identity_key_public = identity.identityKeyPublic,
            trusted = identity.trusted,
            timestamp = identity.timestamp.toEpochMilli(),
        )
    }

    override fun getUntrustedIdentities(): List<IdentityCache> =
        database.identityCacheQueries.getUntrusted().executeAsList().map { it.toDomain() }

    override fun getPinnedAccountKey(userTag: String): PinnedAccountKey? =
        database.pinnedAccountKeyQueries.get(userTag).executeAsOneOrNull()?.toDomain()

    override fun savePinnedAccountKey(pinnedAccountKey: PinnedAccountKey) {
        database.pinnedAccountKeyQueries.save(
            user_tag = pinnedAccountKey.userTag,
            account_public_key = pinnedAccountKey.accountPublicKey,
            timestamp = pinnedAccountKey.timestamp.toEpochMilli(),
        )
    }

    override fun deleteAll() {
        database.transaction {
            database.identityKeysQueries.deleteAll()
            database.signedPreKeyQueries.deleteAll()
            database.ecPreKeyQueries.deleteAll()
            database.kyberPreKeyQueries.deleteAll()
            database.sessionRecordQueries.deleteAll()
            database.identityCacheQueries.deleteAll()
            database.pinnedAccountKeyQueries.deleteAll()
        }
    }
}
