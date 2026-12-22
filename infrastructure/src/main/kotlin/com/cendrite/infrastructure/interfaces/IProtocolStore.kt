package com.cendrite.infrastructure.interfaces

import com.cendrite.domain.encryption.EcPreKey
import com.cendrite.domain.encryption.IdentityCache
import com.cendrite.domain.encryption.IdentityKeys
import com.cendrite.domain.encryption.KyberPreKey
import com.cendrite.domain.encryption.PinnedAccountKey
import com.cendrite.domain.encryption.SessionRecord
import com.cendrite.domain.encryption.SignedPreKey

internal interface IProtocolStore {
    fun createKeyBundle(
        identityKeys: IdentityKeys,
        signedPreKey: SignedPreKey,
        ecPreKeys: List<EcPreKey>,
        kyberPreKey: KyberPreKey,
    )

    fun getRegistrationId(): Long

    fun getIdentityKeyPair(): IdentityKeys

    fun getSignedPreKey(keyId: Long): SignedPreKey?

    fun storeSignedPreKey(signedPreKey: SignedPreKey)

    fun getPreKey(id: Long): EcPreKey?

    fun getMaxPreKeyId(): Long?

    fun storePreKeys(preKeys: List<EcPreKey>)

    fun deletePreKey(id: Long)

    fun getKyberPreKey(id: Long): KyberPreKey?

    fun storeKyberPreKey(kyberPreKey: KyberPreKey)

    fun getSession(encodedAddress: String): SessionRecord?

    fun storeSession(session: SessionRecord)

    fun getIdentityCache(encodedAddress: String): IdentityCache?

    fun saveIdentity(identity: IdentityCache)

    fun getUntrustedIdentities(): List<IdentityCache>

    fun getPinnedAccountKey(userTag: String): PinnedAccountKey?

    fun savePinnedAccountKey(pinnedAccountKey: PinnedAccountKey)

    fun deleteAll()
}
