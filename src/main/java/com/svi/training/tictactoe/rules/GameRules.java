package com.svi.training.tictactoe.rules;

import com.svi.training.tictactoe.enums.ErrorMessage;
import com.svi.training.tictactoe.enums.GameResult;
import com.svi.training.tictactoe.enums.Symbol;
import com.svi.training.tictactoe.exception.InvalidMoveException;
import com.svi.training.tictactoe.model.Move;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * The Tic Tac Toe rules. Cells are numbered 0 to 8, left to right, top to bottom.
 */
@Component
public class GameRules {

    private static final int BOARD_SIZE = 9;

    private static final int[][] WIN_LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    /** Throws InvalidMoveException if the new move breaks a rule. */
    public void checkMove(Move move, List<Move> savedMoves) {
        if (findResult(savedMoves) != GameResult.UNFINISHED) {
            throw new InvalidMoveException(ErrorMessage.GAME_FINISHED.format());
        }
        for (Move saved : savedMoves) {
            checkLocation(move, saved);
            checkSymbol(move, saved);
        }
        checkTurn(move, savedMoves);
    }

    /** The 9 cells. An empty cell is null. */
    public Symbol[] findBoard(List<Move> moves) {
        Symbol[] board = new Symbol[BOARD_SIZE];
        for (Move move : moves) {
            board[move.location()] = move.symbol();
        }
        return board;
    }

    /** The 3 winning cells, or an empty list if nobody has won. */
    public List<Integer> findWinLine(List<Move> moves) {
        Symbol[] board = findBoard(moves);
        for (int[] line : WIN_LINES) {
            Symbol first = board[line[0]];
            if (first != null && first == board[line[1]] && first == board[line[2]]) {
                return List.of(line[0], line[1], line[2]);
            }
        }
        return List.of();
    }

    public GameResult findResult(List<Move> moves) {
        if (!findWinLine(moves).isEmpty()) {
            return moves.getLast().symbol() == Symbol.X ? GameResult.X_WON : GameResult.O_WON;
        }
        return moves.size() == BOARD_SIZE ? GameResult.DRAW : GameResult.UNFINISHED;
    }

    /** Players take turns, so the next turn is the opposite of the last move. */
    public Symbol findTurn(List<Move> moves, Symbol starter) {
        return moves.isEmpty() ? starter : moves.getLast().symbol().opposite();
    }

    private void checkLocation(Move move, Move saved) {
        if (move.location() == saved.location()) {
            throw new InvalidMoveException(ErrorMessage.LOCATION_TAKEN.format());
        }
    }

    /** A player keeps the same symbol, and the other player can't use it. */
    private void checkSymbol(Move move, Move saved) {
        boolean samePlayer = move.playerid().equals(saved.playerid());
        boolean sameSymbol = move.symbol() == saved.symbol();
        if (samePlayer && !sameSymbol) {
            throw new InvalidMoveException(ErrorMessage.SYMBOL_CHANGED.format());
        }
        if (!samePlayer && sameSymbol) {
            throw new InvalidMoveException(ErrorMessage.SYMBOL_TAKEN.format(move.symbol()));
        }
    }

    private void checkTurn(Move move, List<Move> savedMoves) {
        if (!savedMoves.isEmpty() && savedMoves.getLast().symbol() == move.symbol()) {
            throw new InvalidMoveException(ErrorMessage.NOT_YOUR_TURN.format(move.symbol()));
        }
    }
}
