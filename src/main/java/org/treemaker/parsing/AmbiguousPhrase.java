package org.treemaker.parsing;

import java.util.ArrayList;
import java.util.Optional;

import org.treemaker.phrases.Article;
import org.treemaker.phrases.Noun;
import org.treemaker.phrases.Phrase;
import org.treemaker.phrases.Verb;

public class AmbiguousPhrase {
    private ArrayList<Phrase> meanings;
    private boolean solved = false;

    public AmbiguousPhrase() {
        meanings = new ArrayList<>();
    }

    public boolean isSolved() {
        return solved;
    }

    public void addMeaning(Phrase meaning) {
        meanings.add(meaning);
    }

    public Phrase getAny() {
        return meanings.getFirst();
    }

    public Phrase getOnly() throws IllegalStateException {
        if (meanings.size() != 1)
            throw new IllegalStateException("AmbiguousPhrase has more then one meaning");
        return meanings.getFirst();
    }

    public int countMeanings() {
        return meanings.size();
    }

    public <T extends Phrase> int countMeanings(Class<T> meaning) {
        int amount = 0;
        for (Phrase p : meanings) {
            if (meaning.isInstance(p))
                amount++;
        }
        return amount;
    }

    public <T extends Phrase> boolean containsMeaning(Class<T> meaning) {
        for (Phrase p : meanings) {
            if (meaning.isInstance(p))
                return true;
        }
        return false;
    }

    public <T extends Phrase> ArrayList<T> getAllPhrases(Class<T> meaning) {
        ArrayList<T> out = new ArrayList<>();
        for (Phrase p : meanings) {
            if (meaning.isInstance(p)) {
                out.add(meaning.cast(p));
            }
        }
        return out;
    }

    public <T extends Phrase> T getPhrase(Class<T> meaning) throws IllegalStateException {
        if (countMeanings(meaning) != 1)
            throw new IllegalStateException("Cannot call function: getPhrase with more then one meaning");

        for (Phrase p : meanings) {
            if (meaning.isInstance(p))
                return meaning.cast(p);
        }
        throw new IllegalStateException("No meaning of the requested type");
    }

    private <T extends Phrase> Optional<T> composeOptional(T phrase){
        solved = true;
        return Optional.of(phrase);
    }

    public Optional<? extends Phrase> trySolve(Sentence sentence) {
        if (solved)
            return Optional.empty();

        if (countMeanings() == 1) {
            return composeOptional(getOnly());
        }

        if (containsMeaning(Article.class) && !sentence.contains(Article.class)) {
            if (countMeanings(Article.class) == 1) {
                return composeOptional(getPhrase(Article.class));
            }
            if (countMeanings(Article.class) > 1) {
                if (!sentence.contains(Noun.class))
                    return Optional.empty();

                Noun n = sentence.getFirst(Noun.class).get();
                for (Article a : getAllPhrases(Article.class)) {
                    if (a.getGender().equals(n.getGender())) {
                        return composeOptional(a);
                    }
                }
            }
            // could not resolve article ambiguity
            return Optional.empty();
        }
        if (containsMeaning(Noun.class) && !sentence.contains(Noun.class)) {
            return composeOptional(getPhrase(Noun.class));
        }
        if (containsMeaning(Verb.class) && !sentence.contains(Verb.class)) {
            for (Verb v : getAllPhrases(Verb.class)) {
                if (v.getMode().equalsIgnoreCase("impr") && sentence.contains(Noun.class))
                    continue;
                return composeOptional(v);
            }
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Start of the AmbiguousPhrase: \n");
        for (Phrase p : meanings) {
            sb.append(p).append("\n");
        }
        sb.append("End of the AmbiguousPhrase");
        return sb.toString();
    }
}