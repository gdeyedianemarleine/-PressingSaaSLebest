package com.example.feature.auth

enum class PasswordStrength(val labelFr: String, val score: Int) {
    EMPTY("", 0),
    WEAK("Faible", 1),
    MEDIUM("Moyen", 2),
    STRONG("Fort", 3)
}

data class LoginValidationResult(
    val emailError: String? = null,
    val passwordError: String? = null
) {
    val isValid: Boolean get() = emailError == null && passwordError == null
}

data class RegistrationValidationResult(
    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val phoneError: String? = null,
    val termsError: String? = null
) {
    val isValid: Boolean
        get() = fullNameError == null &&
            emailError == null &&
            passwordError == null &&
            confirmPasswordError == null &&
            phoneError == null &&
            termsError == null

    val firstError: String?
        get() = fullNameError ?: emailError ?: passwordError ?: confirmPasswordError ?: phoneError ?: termsError
}

object AuthInputValidator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateEmail(rawEmail: String): String? {
        val email = rawEmail.trim()
        return when {
            email.isEmpty() -> "L'adresse e-mail est obligatoire."
            email.length > 160 -> "L'adresse e-mail est trop longue."
            !EMAIL_REGEX.matches(email) -> "Format d'adresse e-mail invalide."
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Le mot de passe est obligatoire."
            password.length < 8 -> "Le mot de passe doit contenir au moins 8 caractères."
            else -> null
        }
    }

    fun validateRegistrationPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Le mot de passe est obligatoire."
            password.length < 8 -> "Minimum 8 caractères requis."
            !password.any(Char::isUpperCase) -> "Ajoutez au moins une lettre majuscule."
            !password.any(Char::isLowerCase) -> "Ajoutez au moins une lettre minuscule."
            !password.any(Char::isDigit) -> "Ajoutez au moins un chiffre."
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isEmpty() -> "Veuillez confirmer le mot de passe."
            password != confirmPassword -> "Les mots de passe ne correspondent pas."
            else -> null
        }
    }

    fun validateFullName(rawName: String): String? {
        return if (rawName.trim().length < 2) {
            "Veuillez saisir votre nom complet (2 caractères minimum)."
        } else {
            null
        }
    }

    fun validateOptionalPhone(rawPhone: String): String? {
        val trimmed = rawPhone.trim()
        if (trimmed.isEmpty()) return null
        val digits = trimmed.count(Char::isDigit)
        return if (digits < 8) {
            "Numéro de téléphone invalide (8 chiffres minimum)."
        } else {
            null
        }
    }

    private val PHONE_REGEX = Regex("^\\+?[0-9][0-9 .-]{7,18}$")

    fun validateIdentifier(rawIdentifier: String): String? {
        val value = rawIdentifier.trim()
        return when {
            value.isEmpty() -> "L'e-mail ou le numéro de téléphone est obligatoire."
            EMAIL_REGEX.matches(value) -> null
            PHONE_REGEX.matches(value) && value.count(Char::isDigit) >= 8 -> null
            else -> "Format d'e-mail ou de numéro invalide."
        }
    }

    fun validateCompanyName(rawCompany: String): String? {
        return if (rawCompany.trim().length < 2) {
            "Le nom du pressing ou de l'entreprise est obligatoire."
        } else {
            null
        }
    }

    fun validateInvitationCode(rawCode: String): String? {
        return if (rawCode.trim().length < 3) {
            "Le code d'invitation est obligatoire."
        } else {
            null
        }
    }

    fun passwordStrength(password: String): PasswordStrength {
        if (password.isEmpty()) return PasswordStrength.EMPTY
        var checks = 0
        if (password.length >= 8) checks++
        if (password.any(Char::isUpperCase) && password.any(Char::isLowerCase)) checks++
        if (password.any(Char::isDigit)) checks++
        if (password.any { !it.isLetterOrDigit() } || password.length >= 12) checks++
        return when {
            checks <= 1 -> PasswordStrength.WEAK
            checks == 2 -> PasswordStrength.MEDIUM
            else -> PasswordStrength.STRONG
        }
    }

    fun validateLoginForm(email: String, password: String): LoginValidationResult {
        return LoginValidationResult(
            emailError = validateIdentifier(email),
            passwordError = validateLoginPassword(password)
        )
    }

    fun validateGoogleRegistration(
        fullName: String,
        phone: String,
        acceptTerms: Boolean
    ): RegistrationValidationResult {
        return RegistrationValidationResult(
            fullNameError = validateFullName(fullName),
            phoneError = validateOptionalPhone(phone),
            termsError = if (!acceptTerms) "Veuillez accepter les conditions d'utilisation pour continuer." else null
        )
    }

    fun validateEmailRegistration(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        phone: String,
        acceptTerms: Boolean
    ): RegistrationValidationResult {
        return RegistrationValidationResult(
            fullNameError = validateFullName(fullName),
            emailError = validateEmail(email),
            passwordError = validateRegistrationPassword(password),
            confirmPasswordError = validateConfirmPassword(password, confirmPassword),
            phoneError = validateOptionalPhone(phone),
            termsError = if (!acceptTerms) "Veuillez accepter les conditions d'utilisation pour continuer." else null
        )
    }
}
