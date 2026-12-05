package com.cs360.weighttracker.data.utils

import org.mindrot.jbcrypt.BCrypt

object PasswordHasher {
    /**
     * Hashes a password using SHA-256 from plain text.
     *
     * @param plainText The plain text string to hash.
     * @return The hashed string.
     */
    fun hash(plainText: String): String {
        return BCrypt.hashpw(plainText, BCrypt.gensalt())
    }
}