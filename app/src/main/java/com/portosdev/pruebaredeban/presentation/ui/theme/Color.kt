package com.portosdev.pruebaredeban.presentation.ui.theme

import androidx.compose.ui.graphics.Color

// ==========================================
// Paleta de Colores Base (Basada en el Mockup)
// ==========================================

// Primarios (Marca Redeban / Acciones principales)
val BluePrimary = Color(0xFF2563EB)   // blue-600 en el mockup
val BlueSecondary = Color(0xFF3B82F6) // blue-500
val Blue300 = Color(0xFF93C5FD)
val BlueDark = Color(0xFF1D4ED8)      // blue-700 (Para estados "pressed")
val BlueText = Color(0xFFDBEAFE) //blue-100(Para Textos)

// Neutros (Fondos y Textos)
val Gray900 = Color(0xFF111827) // Textos principales oscuros (ej. "$ 11.000")
val Gray700 = Color(0xFF374151) // Textos secundarios oscuros
val Gray500 = Color(0xFF6B7280) // Textos descriptivos (ej. la tarjeta enmascarada)
val Gray400 = Color(0xFF9CA3AF) // Fechas y textos muy tenues
val Gray100 = Color(0xFFF3F4F6) // Bordes de las tarjetas
val Gray50 = Color(0xFFF9FAFB)  // Fondo general de la pantalla de historial
val White = Color(0xFFFFFFFF)   // Fondo de las tarjetas

// ==========================================
// Colores Semánticos (Estados de Transacción)
// ==========================================

// Aprobada (Verde) - Visto en el tag de la tarjeta
val SuccessGreenText = Color(0xFF15803D) // green-700
val SuccessGreenBg = Color(0xFFDCFCE3)   // green-100

// Rechazada (Rojo)
val ErrorRedText = Color(0xFFB91C1C)     // red-700
val ErrorRedBg = Color(0xFFFEE2E2)       // red-100

//Anulado(Gris)
val AnnulGayText = Color(0xFF4B5563)
val AnnulGrayBg = Color(0xFFF3F4F6)

// Anular / Advertencias (Naranja) - Visto en el botón de la tarjeta
val WarningOrangeText = Color(0xFFF97316) // orange-500
val WarningOrangeBg = Color(0xFFFFF7ED)   // orange-50