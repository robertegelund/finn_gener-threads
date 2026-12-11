import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Hovedprogram {
    public static final int ANT_FLETTETRAADER = 8;
    public static void main(String[] args) {
        if(args.length == 0) {
            System.out.println("[ERROR] Du maa sende inn mappestien som argument til programmet: " + 
            "java Hovedprogram mappesti");
            System.exit(1);
        }
        
        Scanner sc = null;
        try {
            sc = new Scanner(new File(args[0] + "/metadata.csv")); 
        } catch(FileNotFoundException e) {
            System.out.println("[ERROR] Finner ikke filen: metadata.csv. Soerg for at mappestien er korrekt.");
            System.exit(1);
        }

        // Oppretter monitorer, leser inn filer og legger inn subsekvenser
        Monitor2 monitorVirus = new Monitor2();
        Monitor2 monitorIkkeVirus = new Monitor2();
        
        System.out.println("\nStarter innlesning, produksjon og fletting av hashmaps...\n");

        List<Thread> lesetraader = new ArrayList<>(); 
        while(sc.hasNextLine()) {
            String linje = sc.nextLine().trim();
            if(linje.isEmpty()) continue;
            String[] deler = linje.split(",");
            String filnavn = args[0] + "/" + deler[0];
            Thread nyTraad = null;

            if(deler.length > 1 && deler[1].equals("True")) {
                nyTraad = new Thread(new LeseTraad(monitorVirus, filnavn));
            } else if(deler.length > 1 && deler[1].equals("False")) {
                nyTraad = new Thread(new LeseTraad(monitorIkkeVirus, filnavn));
            } else {
                System.out.println("[ERROR] Ugyldig linje i metadata.csv hoppes over: " + linje);
                continue;
            }

            lesetraader.add(nyTraad);
            nyTraad.start();
        }
        
        // Soerger for at main-traaden venter til alle lesetraadene er ferdige foer flettetraadene opprettes
        try {
            for(Thread traad : lesetraader) {
                traad.join();
            }
        } catch (InterruptedException e) {
            System.out.println("[ERROR] Main-traaden ble avbrutt. Programmet avsluttes.");
            System.exit(1);
        }
        
        // Antall som skal flettes blir én mindre enn stoerrelsen til beholderen
        monitorVirus.settFlettingerIgjen(monitorVirus.antall() - 1);
        monitorIkkeVirus.settFlettingerIgjen(monitorIkkeVirus.antall() - 1);

        
        List<Thread> flettetraader = new ArrayList<>();
        for(int i = 0; i < ANT_FLETTETRAADER; i++) {
            Thread fletterVirus = new Thread(new FletteTraad(monitorVirus));
            Thread fletterIkkeVirus = new Thread(new FletteTraad(monitorIkkeVirus));
            flettetraader.add(fletterVirus); flettetraader.add(fletterIkkeVirus);
            fletterVirus.start(); fletterIkkeVirus.start();
        }
        
        // Soerger for at main-traaden venter til alle flettetraadene er ferdige
        try {
            for(Thread traad : flettetraader) {
                traad.join();
            }
        } catch(InterruptedException e) {
                System.out.println("[ERROR] Main-traaden ble avbrutt. Programmet avsluttes.");
                System.exit(1);
        }

        // Finner subsekvensene som forekommer i stoerre grad hos de som har hatt viruset
        // En gruppe uten filer i metadata.csv gir et tomt register, og regnes da som en tom HashMap
        Map<String, Subsekvens> hMapVirus =
            monitorVirus.antall() > 0 ? monitorVirus.hentForste() : new HashMap<>();
        Map<String, Subsekvens> hMapIkkeVirus =
            monitorIkkeVirus.antall() > 0 ? monitorIkkeVirus.hentForste() : new HashMap<>();
        sorterFrekvenser(hMapVirus, hMapIkkeVirus);
    }
     
    
    public static void sorterFrekvenser(
            Map<String, Subsekvens> hMapVirus, Map<String, Subsekvens> hMapIkkeVirus) {

                Map<Integer, List<Subsekvens>> kategoriserteFrekvenser = new HashMap<>();
                
                int dominantFrekvens = 0;
                for(Subsekvens subsekVirus : hMapVirus.values()) {
                    Subsekvens subsekIkkeVirus = hMapIkkeVirus.get(subsekVirus.subsekvens);
                    
                    int frekvensDiff = subsekVirus.hentAntall();
                    if(subsekIkkeVirus != null) frekvensDiff -= subsekIkkeVirus.hentAntall();
                    if(frekvensDiff <= 0) continue;

                    // Den dominante frekvensen er den hoeyeste differansen
                    dominantFrekvens = Math.max(dominantFrekvens, frekvensDiff);
                    kategoriserteFrekvenser.computeIfAbsent(frekvensDiff, k -> new ArrayList<>()).add(subsekVirus);
                }

                printDominanteSubsekvenser(kategoriserteFrekvenser, dominantFrekvens);
    }


    public static void printDominanteSubsekvenser(
        Map<Integer, List<Subsekvens>> kategoriserte, int dominantFrekvens) {

            if(dominantFrekvens < 7) {
                System.out.printf(
                    "\nSubsekvens(er) som forekommer oftest blant de smittede, med %d flere forekomster:\n",
                    dominantFrekvens
                );
                for(Subsekvens subsek : kategoriserte.getOrDefault(dominantFrekvens, new ArrayList<>())) {
                    System.out.println(subsek);
                }
                System.out.println();
            } else {
                for(Integer frekvensDiff : kategoriserte.keySet()) {
                    if(frekvensDiff >= 7) {
                        System.out.printf(
                            "\nSubsekvens(er) som forekommer oftest blant de smittede, med %d flere forekomster:\n",
                            frekvensDiff
                );
                        for(Subsekvens subsek : kategoriserte.get(frekvensDiff)) {
                            System.out.println(subsek);
                        }
                    }
                }
                System.out.println();
            }
    }
}
