package mqtt;
// PER INGRESSO-TELEPASS



public class TopicRegistry {

    /**
     * Topic per richiesta uscita da trasmettitore telepass
     * Esempio: pissir/user/4/telepass_exit
     */
    public static String userExitTelepass(int caselloId) {
        return "pissir/user/" + caselloId + "/telepass_exit";
    }

    /**
     * Topic per notifica uscita verso management
     * Esempio: pissir/uscita/telepass/4/exit
     */
    public static String uscitaTelepassExit(int caselloId) {
        return "pissir/uscita/telepass/" + caselloId + "/exit";
    }
}