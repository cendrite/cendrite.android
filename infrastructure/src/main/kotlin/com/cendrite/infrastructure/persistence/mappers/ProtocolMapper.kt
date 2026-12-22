package com.cendrite.infrastructure.persistence.mappers

import com.cendrite.domain.encryption.EcPreKey
import com.cendrite.domain.encryption.IdentityCache
import com.cendrite.domain.encryption.IdentityKeys
import com.cendrite.domain.encryption.KyberPreKey
import com.cendrite.domain.encryption.PinnedAccountKey
import com.cendrite.domain.encryption.SessionRecord
import com.cendrite.domain.encryption.SignedPreKey
import com.cendrite.infrastructure.persistence.schema.Ec_pre_key
import com.cendrite.infrastructure.persistence.schema.Identity_cache
import com.cendrite.infrastructure.persistence.schema.Identity_keys
import com.cendrite.infrastructure.persistence.schema.Kyber_pre_key
import com.cendrite.infrastructure.persistence.schema.Pinned_account_key
import com.cendrite.infrastructure.persistence.schema.Session_record
import com.cendrite.infrastructure.persistence.schema.Signed_pre_key
import java.time.Instant

internal fun Identity_keys.toDomain(): IdentityKeys =
    IdentityKeys(id, registration_id, identity_key_public, identity_key_private)

internal fun Signed_pre_key.toDomain(): SignedPreKey =
    SignedPreKey(key_id, public_key, private_key, signature, Instant.ofEpochMilli(created_at))

internal fun Ec_pre_key.toDomain(): EcPreKey = EcPreKey(id = id, privateKey = private_key, publicKey = public_key)

internal fun Kyber_pre_key.toDomain(): KyberPreKey = KyberPreKey(id, record)

internal fun Session_record.toDomain(): SessionRecord = SessionRecord(encoded_address, record)

internal fun Identity_cache.toDomain(): IdentityCache =
    IdentityCache(encoded_address, identity_key_public, trusted, Instant.ofEpochMilli(timestamp))

internal fun Pinned_account_key.toDomain(): PinnedAccountKey =
    PinnedAccountKey(user_tag, account_public_key, Instant.ofEpochMilli(timestamp))
