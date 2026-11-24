package cl.duoc.msReportes.client;

import cl.duoc.msReportes.dto.CompromisoCobranza;

public interface CobranzaClient {

    CompromisoCobranza obtener(String folio);

    CompromisoCobranza marcarEnRevision(String folio);

    CompromisoCobranza resolverRevision(String folio, String estado);
}
