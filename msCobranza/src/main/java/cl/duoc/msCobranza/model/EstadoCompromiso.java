package cl.duoc.msCobranza.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

import java.text.Normalizer;

@Schema(description = "Estado de un compromiso de pago. En JSON se usa la etiqueta (por ejemplo \"En revisión\"); al recibir también se acepta el nombre (EN_REVISION) sin distinguir tildes ni mayúsculas",
        type = "string", allowableValues = {"Pendiente", "Vencido", "En revisión", "Pagado", "Anulado"})
public enum EstadoCompromiso {
    @Schema(description = "Por pagar, aún no vence")
    PENDIENTE("Pendiente"),
    @Schema(description = "Venció sin pagarse; se cobra el monto más el recargo")
    VENCIDO("Vencido"),
    @Schema(description = "Tiene un reporte en revisión")
    EN_REVISION("En revisión"),
    @Schema(description = "Pagado, con comprobante emitido")
    PAGADO("Pagado"),
    @Schema(description = "Anulado, ya no se cobra")
    ANULADO("Anulado");

    private final String etiqueta;

    EstadoCompromiso(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @JsonValue
    public String getEtiqueta() {
        return etiqueta;
    }

    @JsonCreator
    public static EstadoCompromiso desde(String valor) {
        if (valor == null) {
            return null;
        }
        String buscado = normalizar(valor);
        for (EstadoCompromiso e : values()) {
            if (normalizar(e.etiqueta).equals(buscado) || normalizar(e.name()).equals(buscado)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de compromiso no válido: " + valor);
    }

    private static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.trim().replace('_', ' ').toLowerCase();
    }
}
