package com.barmajaa.munazzimmeemalef.domain.error

sealed class DomainException(message: String) : IllegalStateException(message) {
    data class EntityNotFound(
        val entity: String,
        val id: String,
    ) : DomainException("$entity with id '$id' was not found.")

    data class EntityAlreadyExists(
        val entity: String,
        val id: String,
    ) : DomainException("$entity with id '$id' already exists.")

    data class BusinessRuleViolation(
        val rule: String,
    ) : DomainException(rule)
}