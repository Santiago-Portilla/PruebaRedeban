package com.portosdev.pruebaredeban.core

import com.portosdev.pruebaredeban.domain.model.Transaction

/**
 * Resultado de operaciones transaccionales del dominio.
 *
 * Vive en core porque se usa desde dominio, data y presentación sin exponer
 * detalles de Retrofit, DTOs, Room o excepciones técnicas hacia la UI.
 */
sealed interface PaymentOperationResult {

    /**
     * Estado transitorio usado por ViewModels/UI mientras se ejecuta una operación.
     */
    data object Loading : PaymentOperationResult

    /**
     * Operación aprobada o completada correctamente.
     */
    data class Success(val transaction: Transaction) : PaymentOperationResult

    /**
     * Operación rechazada por regla de negocio o respuesta del autorizador.
     */
    data class Rejected(val transaction: Transaction) : PaymentOperationResult

    /**
     * Error técnico, de conectividad, timeout, servidor o datos inválidos.
     */
    data class NetworkError(val message: String) : PaymentOperationResult
}
