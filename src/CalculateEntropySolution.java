import java.util.*;
import java.io.*;
import java.lang.Math;

public class CalculateEntropySolution { 

    static ArrayList<String> wordleAnswers;
    static ArrayList<String> wordleGuesses;
    static ArrayList<WordEntropy> initialEntropies;

    public static void main(String[] args) throws IOException {
        // reads in valid wordle answers file
        Scanner s = new Scanner(new File("wordle_answers.txt")).useDelimiter(","); 
        wordleAnswers = new ArrayList<>();
        while (s.hasNext()) {  
            wordleAnswers.add(s.next().substring(1, 6));
        }   

        // reads in valid wordle guesses file
        s = new Scanner(new File("wordle_guesses.txt")).useDelimiter(","); 
        wordleGuesses = new ArrayList<>();
        while (s.hasNext()) {
            wordleGuesses.add(s.next().substring(1, 6));
        }
        s.close(); 

        initialEntropies = calculateEntropy(wordleGuesses, wordleAnswers);
        Collections.sort(initialEntropies, new EntropyRank());

        bestWordleGuesses();
        worstWordleGuesses();
    }

    // @params: (ArrayList<String>) guesses is the set of all possible wordle guesses
    //          (ArrayList<String>) answers is the subset of valid wordle answers in consideration
    // @return: (ArrayList<WordEntropy>) the list of guesses and their calculated entropies
    //              entropy is defined as expected information value, which is calculated from 
    //              a summation of P(coloring) * -log_2(P(coloring))
    //              P(coloring) = # of answers that match the coloring / total # of possible answers
    //              information value is measured in bits, 1 bit of information halves the set of possible answers
    public static ArrayList<WordEntropy> calculateEntropy(ArrayList<String> guesses, ArrayList<String> answers) {
        ArrayList<WordEntropy> entropies = new ArrayList<>();

        // YOUR CODE HERE:

        // START SOLUTION
        for (String guess : guesses) {
            int[] matches = new int[243];           
            
            for (String answer : answers) {
                int[] coloringArr = computeColoring(guess, answer);
                int coloringIndex = computeIndex(coloringArr);
                matches[coloringIndex] += 1;
            }

            double entropy = 0.0;
            for (int i = 0; i < 243; i++) {
                double probability = ((double) matches[i]) / ((double) answers.size());
                if (probability > 0) {
                    double information = -1.0 * (Math.log(probability) / Math.log(2));
                    entropy += probability * information;
                }
            }
            entropies.add(new WordEntropy(guess, entropy));
        }
        return entropies;
    }

    // @params: (String) guess word, (String) answer word
    // @return: (int[]) array of a 5 digit base-3 number that uniquely represents a coloring index
    //          gray = 0, yellow = 1, green = 2 and each digit corresponds to a letter
    //          format is {c_0, c_1, c_2, c_3, c_4} = "C R A N E", c_0 = C coloring, c_1 = R coloring, ...
    public static int[] computeColoring(String guess, String answer) {
        int[] coloring = new int[5];

        // COPY PASTE TASK 1 CODE:

        // START SOLUTION
        for (int i = 0; i < 5; i++) {
            coloring[i] = -1;
        }
        
        HashMap<Character, Integer> guessSet = new HashMap<>();
        HashMap<Character, Integer> answerSet = new HashMap<>();
        for (int i = 0; i < 5; i++) {
            char cg = guess.charAt(i);
            char ca = answer.charAt(i);
            if (!guessSet.keySet().contains(cg)) {
                guessSet.put(cg, 0);
            }
            if (!answerSet.keySet().contains(ca)) {
                answerSet.put(ca, 0);
            }
            guessSet.put(cg, guessSet.get(cg) + 1);
            answerSet.put(ca, answerSet.get(ca) + 1);
        }

        for (int i = 0; i < 5; i++) {
            char cg = guess.charAt(i);
            char ca = answer.charAt(i);
            if (cg == ca) {
                coloring[i] = 2;        
                answerSet.put(ca, answerSet.get(ca) - 1);
                guessSet.put(cg, guessSet.get(cg) - 1);
            }
        }

        for (int i = 0; i < 5; i++) {
            char cg = guess.charAt(i);
            if (coloring[i] == -1 && answerSet.keySet().contains(cg) && answerSet.get(cg) > 0 && guessSet.get(cg) > 0) {
                coloring[i] = 1;
                answerSet.put(cg, answerSet.get(cg) - 1);
                guessSet.put(cg, guessSet.get(cg) - 1);
            }
        }

        for (int i = 0; i < 5; i++) {
            if (coloring[i] == -1) {
                coloring[i] = 0;
            }
        }
        // END SOLUTION

        return coloring;
    }

    // @params: (int[]) array representing a 5 digit base-3 coloring
    // @return: (int) the coloring index in base 10, to be used as array indice
    //          array {c_0, c_1, c_2, c_3, c_4} = c_4 * 3^4 + c_3 * 3^3 + c_2 * 3^2 + c_1 * 3^1 + c_0 * 3^0
    public static int computeIndex(int[] coloring) {
        // YOUR CODE HERE:
        
        // START SOLUTION
        int coloringIndex = 0;
        for (int i = 0; i < 5; i++) {
            int base = (int) Math.pow(3, i);
            coloringIndex += coloring[i] * base;
        }
        // END SOLUTION
        
        return coloringIndex;
    }

    // prints solution output
    public static void bestWordleGuesses() {
        System.out.println("Best Wordle Openers:");
        for (int i = 0; i < 10; i++) {
            WordEntropy we = initialEntropies.get(i);
            System.out.println("Rank: " + (i+1) + ", Word: " + we.getWord() + ", Entropy: " + we.getEntropy());
        }
        System.out.println();
    }

    // prints solution output
    public static void worstWordleGuesses() {
        System.out.println("Worst Wordle Openers:");
        for (int i = wordleGuesses.size() - 1; i >= wordleGuesses.size() - 10; i--) {
            WordEntropy we = initialEntropies.get(i);
            System.out.println("Rank: " + (i+1) + ", Word: " + we.getWord() + ", Entropy: " + we.getEntropy());
        }
        System.out.println();
    }
}

// Word Entropy class used for storing word and entropy pairs
class WordEntropy {
    String word;
    double entropy;

    public WordEntropy(String w, double e) {
        this.word = w;
        this.entropy = e;
    }

    public String getWord() {
        return this.word;
    }
    
    public double getEntropy() {
        return this.entropy;
    }
}

// custom comparator for sorting by entropy
// sort by decreasing entropy
// tiebreak lexicographically (alphabetically), must do this or else will error
class EntropyRank implements Comparator<WordEntropy> {
    @Override
    public int compare(WordEntropy we1, WordEntropy we2) {
        // YOUR CODE HERE:

        // START SOLUTION
        if (we2.getEntropy() > we1.getEntropy()) {
            return 1;
        } else if (we1.getEntropy() > we2.getEntropy()) {
            return -1;
        } else {
            return we1.getWord().compareTo(we2.getWord());
        }
        // END SOLUTION
    }
}