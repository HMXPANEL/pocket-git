package com.aor.pocketgit.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class GitFileTest {

    private Set<String> statesOf(String... states) {
        Set<String> set = new HashSet<>();
        for (String state : states) {
            set.add(state);
        }
        return set;
    }

    @Test
    public void singleStateConstructor() {
        GitFile file = new GitFile(new File("/repo/readme.md"), GitFile.MODIFIED);
        assertEquals("readme.md", file.getName().toString());
        assertTrue(file.hasState(GitFile.MODIFIED));
        assertFalse(file.hasState(GitFile.ADDED));
    }

    @Test
    public void stageableStates() {
        assertTrue(GitFile.isStageable(statesOf(GitFile.MODIFIED)));
        assertTrue(GitFile.isStageable(statesOf(GitFile.UNTRACKED_NOT_REMOVED)));
        assertTrue(GitFile.isStageable(statesOf(GitFile.CONFLICTING)));
        assertFalse(GitFile.isStageable(statesOf(GitFile.ADDED)));
        assertFalse(GitFile.isStageable(statesOf(GitFile.COMMITED)));
    }

    @Test
    public void unstageableStates() {
        assertTrue(GitFile.isUnstageable(statesOf(GitFile.ADDED)));
        assertTrue(GitFile.isUnstageable(statesOf(GitFile.CHANGED)));
        assertTrue(GitFile.isUnstageable(statesOf(GitFile.REMOVED)));
        assertFalse(GitFile.isUnstageable(statesOf(GitFile.MODIFIED)));
    }

    @Test
    public void diffableAndRevertableStates() {
        assertTrue(GitFile.isDiffable(statesOf(GitFile.MODIFIED)));
        assertTrue(GitFile.isDiffable(statesOf(GitFile.ADDED)));
        assertFalse(GitFile.isDiffable(statesOf(GitFile.COMMITED)));
        assertTrue(GitFile.isRevertable(statesOf(GitFile.MISSING)));
        assertTrue(GitFile.isRevertable(statesOf(GitFile.MODIFIED)));
        assertFalse(GitFile.isRevertable(statesOf(GitFile.ADDED)));
    }

    @Test
    public void blameableRequiresSoleCommitedState() {
        assertTrue(GitFile.isBlameable(statesOf(GitFile.COMMITED)));
        assertFalse(GitFile.isBlameable(statesOf(GitFile.COMMITED, GitFile.MODIFIED)));
        assertFalse(GitFile.isBlameable(statesOf(GitFile.MODIFIED)));
    }

    @Test
    public void removableAndDeletableStates() {
        assertTrue(GitFile.isRemovable(statesOf(GitFile.ADDED)));
        assertTrue(GitFile.isRemovable(statesOf(GitFile.MISSING)));
        assertFalse(GitFile.isRemovable(statesOf(GitFile.UNTRACKED)));
        assertTrue(GitFile.isDeletable(statesOf(GitFile.UNTRACKED)));
        assertTrue(GitFile.isDeletable(statesOf(GitFile.IGNORED)));
        assertFalse(GitFile.isDeletable(statesOf(GitFile.MISSING)));
    }
}
