package tn.isims.location.config;

import java.util.Map;
import java.util.Optional;

/**
 * Photos réelles des modèles du jeu de démonstration, hébergées sur Wikimedia Commons
 * (licences libres Creative Commons : l'auteur et la licence sont affichés avec la photo).
 */
final class PhotosDemo {

    record Photo(String url, String credit) { }

    private static final Map<String, Photo> PHOTOS = Map.ofEntries(
            Map.entry("Renault Clio 5", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c6/Renault_Clio_V_%282023%29_1X7A1577.jpg/960px-Renault_Clio_V_%282023%29_1X7A1577.jpg",
                    "Photo : Alexander-93 / Wikimedia Commons, CC BY-SA 4.0")),
            Map.entry("Peugeot 208", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/3d/Peugeot_208_II_1.2_PureTech_100_%282021%29_%2852187492875%29.jpg/960px-Peugeot_208_II_1.2_PureTech_100_%282021%29_%2852187492875%29.jpg",
                    "Photo : Charles from Port Chester, New York / Wikimedia Commons, CC BY 2.0")),
            Map.entry("Volkswagen Passat", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/91/VW_Passat_B8_Limousine_2.0_TDI_Highline.JPG/960px-VW_Passat_B8_Limousine_2.0_TDI_Highline.JPG",
                    "Photo : TD / Wikimedia Commons, CC BY-SA 3.0")),
            Map.entry("Hyundai Tucson", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/f1/Hyundai_Tucson_%28NX4%29_1X7A0424.jpg/960px-Hyundai_Tucson_%28NX4%29_1X7A0424.jpg",
                    "Photo : Alexander Migl / Wikimedia Commons, CC BY-SA 4.0")),
            Map.entry("Renault Master", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/7a/2015_Renault_Master_Mm35_Business_DCi_2.3_Front.jpg/960px-2015_Renault_Master_Mm35_Business_DCi_2.3_Front.jpg",
                    "Photo : Vauxford / Wikimedia Commons, CC BY-SA 4.0")),
            Map.entry("Kia Picanto", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/be/2017_Kia_Picanto_GT-Line_S_1.2_Front.jpg/960px-2017_Kia_Picanto_GT-Line_S_1.2_Front.jpg",
                    "Photo : Vauxford / Wikimedia Commons, CC BY-SA 4.0")),
            Map.entry("Toyota Corolla", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/bc/Toyota_Corolla_sedan_E210_hydrid.jpg/960px-Toyota_Corolla_sedan_E210_hydrid.jpg",
                    "Photo : Mateusmatsuda / Wikimedia Commons, CC BY 4.0")),
            Map.entry("Kia Sportage", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5a/Kia_Sportage_%28NQ5%29_1X7A0326.jpg/960px-Kia_Sportage_%28NQ5%29_1X7A0326.jpg",
                    "Photo : Alexander Migl / Wikimedia Commons, CC BY-SA 4.0")),
            Map.entry("Dacia Duster", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/00/Dacia_Duster_II_Facelift_IAA_2021_1X7A0132.jpg/960px-Dacia_Duster_II_Facelift_IAA_2021_1X7A0132.jpg",
                    "Photo : Alexander Migl / Wikimedia Commons, CC BY-SA 4.0")),
            Map.entry("Fiat 500", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/94/Fiat_500_C_Type_312_FL_Nero_Puro_%282%29.jpg/960px-Fiat_500_C_Type_312_FL_Nero_Puro_%282%29.jpg",
                    "Photo : Damian B Oh / Wikimedia Commons, CC BY-SA 4.0")),
            Map.entry("Skoda Octavia", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/69/Skoda_Octavia_IV_Combi_RS_1X7A0352.jpg/960px-Skoda_Octavia_IV_Combi_RS_1X7A0352.jpg",
                    "Photo : Alexander Migl / Wikimedia Commons, CC BY-SA 4.0")),
            Map.entry("Peugeot Partner", new Photo(
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/00/2018_Peugeot_Partner_Tepee_Active_Front.jpg/960px-2018_Peugeot_Partner_Tepee_Active_Front.jpg",
                    "Photo : Vauxford / Wikimedia Commons, CC BY-SA 4.0")));

    private PhotosDemo() { }

    static Optional<Photo> pour(String marque, String modele) {
        return Optional.ofNullable(PHOTOS.get(marque + " " + modele));
    }
}
