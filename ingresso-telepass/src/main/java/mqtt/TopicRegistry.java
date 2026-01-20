// PER INGRESSO-TELEPASS
package mqtt;

public class TopicRegistry {

    /**
     * Topic per richiesta ingresso da trasmettitore telepass
     * Esempio: pissir/user/1/telepass_enter
     */
    public static String userRequestTelepass(int caselloId) {
        return "pissir/user/" + caselloId + "/telepass_enter";
    }

    /**
     * Topic per notifica ingresso verso management
     * Esempio: pissir/ingresso/telepass/1/enter
     */
    public static String ingressoTelepassEnter(int caselloId) {
        return "pissir/ingresso/telepass/" + caselloId + "/enter";
    }
}

// ============================================

