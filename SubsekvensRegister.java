import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class SubsekvensRegister {
    private List<Map<String, Subsekvens>> subsekvenser = new ArrayList<>();

    public void settInn(Map<String, Subsekvens> map) {
        subsekvenser.add(map);
    }

    public Map<String, Subsekvens> taUt() {
        return subsekvenser.remove(0);
    }

    public Map<String, Subsekvens> hentForste() {
        return subsekvenser.get(0);
    }

    public int antall() {
        return subsekvenser.size();
    }
    
    public static Map<String, Subsekvens> lesFil(String filnavn) {
        Scanner sc = null;

        try {
            sc = new Scanner(new File(filnavn));
        } catch(FileNotFoundException e) {
            System.out.println("[ERROR] Finner ikke filen: " + filnavn);
            return new HashMap<>();
        }
        
        Map<String, Subsekvens> hMap = new HashMap<>();
        while(sc.hasNextLine()) {
            String linje = sc.nextLine();
            //Hopper over "amino_acid" paa foerste linje i filene i Data, og linjer uten subsekvenser
            if(linje.equals("amino_acid") || linje.length() < 3) continue;

            for(int i = 0; i < linje.length()-2; i++) { 
                String sub = linje.substring(i, i+3);
                if(!hMap.containsKey(sub)) hMap.put(sub, new Subsekvens(sub, 1));
            }
        }
        sc.close();

        return hMap;
    }

    public static Map<String, Subsekvens> slaaSammen(
                Map<String, Subsekvens> hMap1,
                Map<String, Subsekvens> hMap2) {

        Map<String, Subsekvens> stoerst = null, minst = null;
        if(hMap1.size() >= hMap2.size()) {
            stoerst = hMap1; minst = hMap2;
        } else {
            stoerst = hMap2; minst = hMap1;
        }

        // Fletter den minste inn i den stoerste, saa faerrest mulig elementer maa flyttes
        for(Subsekvens sub : minst.values()) {
            Subsekvens eksisterende = stoerst.get(sub.subsekvens);
            if(eksisterende != null) {
                eksisterende.endreAntall(sub.hentAntall());
            } else {
                stoerst.put(sub.subsekvens, sub);
            }
        }
        
        // Den stoerste HashMap er den sammenslaatte HashMap
        return stoerst;
    }
}
