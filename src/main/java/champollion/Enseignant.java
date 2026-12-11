package champollion;

import java.util.ArrayList;
import java.util.List;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    private final List<ServicePrevu> enseignements = new ArrayList<>();
    private final List<Intervention> interventionsPlanifiees = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD" Pour le calcul : 1 heure
     * de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure de TP vaut 0,75h
     * "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevues() {
        double total = 0;
        for (ServicePrevu service : enseignements) {
            total += equivalentTD(service);
        }
        return (int) Math.round(total);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD" Pour
     * le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure
     * de TP vaut 0,75h "équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevuesPourUE(UE ue) {
        double total = 0;
        for (ServicePrevu service : enseignements) {
            if (service.getUe() == ue) {
                total += equivalentTD(service);
            }
        }
        return (int) Math.round(total);
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        for (ServicePrevu service : enseignements) {
            if (service.getUe() == ue) {
                service.setVolumeCM(service.getVolumeCM() + volumeCM);
                service.setVolumeTD(service.getVolumeTD() + volumeTD);
                service.setVolumeTP(service.getVolumeTP() + volumeTP);
                return;
            }
        }
        enseignements.add(new ServicePrevu(ue, volumeCM, volumeTD, volumeTP));
    }

    public boolean enSousService() {
        return heuresPrevues() < 192;
    }

    public void ajouteIntervention(Intervention inter) {
        if (inter.getDuree() > resteAPlanifier(inter.getMatiere(), inter.getType())) {
            throw new IllegalArgumentException("Le service prévu est dépassé");
        }
        interventionsPlanifiees.add(inter);
    }

    public int resteAPlanifier(UE ue, TypeIntervention type) {
        int reste = 0;
        for (ServicePrevu service : enseignements) {
            if (service.getUe() == ue) {
                if (type == TypeIntervention.CM) {
                    reste += service.getVolumeCM();
                } else if (type == TypeIntervention.TD) {
                    reste += service.getVolumeTD();
                } else {
                    reste += service.getVolumeTP();
                }
            }
        }
        for (Intervention inter : interventionsPlanifiees) {
            if (inter.getMatiere() == ue && inter.getType() == type && !inter.isAnnulee()) {
                reste -= inter.getDuree();
            }
        }
        return reste;
    }

    private double equivalentTD(ServicePrevu service) {
        return 1.5 * service.getVolumeCM() + service.getVolumeTD() + 0.75 * service.getVolumeTP();
    }
}
