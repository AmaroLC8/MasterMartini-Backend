package com.mastermartini.interacciones.model;

// Estados posibles de una solicitud de cotización.
public enum EstadoSolicitud {
    NUEVA,       // Recién creada, nadie la ha atendido
    CONTACTADO,  // Un vendedor ya contactó al cliente
    CERRADA      // Terminada (vendida o descartada)
}
