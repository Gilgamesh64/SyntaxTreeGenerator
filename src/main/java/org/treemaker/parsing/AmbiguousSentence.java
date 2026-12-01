package org.treemaker.parsing;

import java.util.ArrayList;

import org.treemaker.phrases.Article;
import org.treemaker.phrases.Noun;
import org.treemaker.phrases.Phrase;
import org.treemaker.phrases.UnknownPhraseException;
import org.treemaker.phrases.Verb;

public class AmbiguousSentence {
    private ArrayList<AmbiguousPhrase> phrases;

    public AmbiguousSentence() {
        phrases = new ArrayList<>();
    }

    public void add(Phrase s) {
        if (phrases.isEmpty() || !s.getForm().equals(phrases.getLast().getAny().getForm())) {
            AmbiguousPhrase as = new AmbiguousPhrase();
            as.addMeaning(s);
            phrases.add(as);
            return;
        } else {
            phrases.getLast().addMeaning(s);
        }
    }

    public Sentence solve() throws UnknownPhraseException{
        Sentence sentence = new Sentence();

        int tries = 2;
        for (int i = 0; i < tries; i++) {
            for (AmbiguousPhrase ap : phrases) {
                ap.trySolve(sentence).ifPresent(
                    (phrase) -> sentence.add(phrase));
            }
        }
        for(AmbiguousPhrase ap : phrases){
            if(!ap.isSolved()){
                throw new UnknownPhraseException("Unable to solve ambiguities for phrase: " + ap);
            }
        }
        return sentence;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (AmbiguousPhrase ap : phrases) {
            sb.append(ap).append("\n\n");
        }
        return sb.toString();
    }
}