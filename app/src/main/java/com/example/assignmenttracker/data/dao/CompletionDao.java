package com.example.assignmenttracker.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.example.assignmenttracker.data.entity.Assignment;
import com.example.assignmenttracker.data.entity.FarmCredit;

/**
 * Finishing an assignment, which spans two tables: the assignment's status and its milpa
 * credit change in one transaction, so a crash can't leave one without the other.
 *
 * <p>An assignment credits the milpa once, ever (a second mark done keeps the first credit).
 * Undo of a mark done takes back only the credit that mark done created.
 */
@Dao
public abstract class CompletionDao {

    @Query("UPDATE assignments SET status = '" + Assignment.STATUS_DONE + "', completedAt = :at, "
            + "updatedAt = :at WHERE id = :id")
    protected abstract int setDone(String id, long at);

    @Query("UPDATE assignments SET status = :openStatus, completedAt = NULL, updatedAt = :updatedAt "
            + "WHERE id = :id")
    protected abstract int reopen(String id, String openStatus, long updatedAt);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract void insertCredit(FarmCredit credit);

    @Query("DELETE FROM farm_credits WHERE assignmentId = :id AND earnedAt >= :since")
    protected abstract int deleteCreditSince(String id, long since);

    /**
     * Marks {@code id} done at {@code at} (completedAt and updatedAt) and credits the milpa.
     *
     * @return rows changed in assignments (0 if the id doesn't exist; then nothing is credited)
     */
    @Transaction
    public int markDone(String id, long at) {
        int rows = setDone(id, at);
        if (rows == 1) insertCredit(FarmCredit.of(id, at));
        return rows;
    }

    /**
     * Undo of the mark done made at {@code since}: back to {@code openStatus} with completedAt
     * cleared, and the credit it created removed (an older credit from an earlier completion stays).
     *
     * @return rows changed in assignments
     */
    @Transaction
    public int undoMarkDone(String id, String openStatus, long since, long updatedAt) {
        int rows = reopen(id, openStatus, updatedAt);
        deleteCreditSince(id, since);
        return rows;
    }
}
