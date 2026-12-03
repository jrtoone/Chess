package ui;

import chess.ChessBoard;
import chess.ChessPosition;
import chess.ChessPiece;

public class ChessBoardRenderer {

    public void drawBoard(ChessBoard board, boolean whitePerspective) {
        int start = whitePerspective ? 8 : 1;
        int end = whitePerspective ? 1 : 8;
        int step = whitePerspective ? -1 : 1;

        for (int row = start; whitePerspective ? row >= end : row <= end; row += step) {
            int colStart = whitePerspective ? 1 : 8;
            int colEnd = whitePerspective ? 8 : 1;
            int colStep = whitePerspective ? 1 : -1;
            System.out.print(row + " ");
            for (int col = colStart;
                 whitePerspective ? col <= colEnd : col >= colEnd;
                 col += colStep) {

                ChessPosition position = new ChessPosition(row, col);
                ChessPiece piece = board.getPiece(position);
                boolean isLightSquare = (row + col) % 2 != 0;
                String background = isLightSquare
                        ? EscapeSequences.SET_BG_COLOR_LIGHT_GREY
                        : EscapeSequences.SET_BG_COLOR_DARK_GREY;
                String foreground = piece != null
                        && piece.getTeamColor() == chess.ChessGame.TeamColor.WHITE
                        ? EscapeSequences.SET_TEXT_COLOR_WHITE
                        : EscapeSequences.SET_TEXT_COLOR_BLACK;
                System.out.print(
                        background
                                + foreground
                                + getPieceSymbol(piece)
                                + EscapeSequences.RESET_TEXT_COLOR
                                + EscapeSequences.RESET_BG_COLOR
                );
            }
            System.out.println();
        }
        System.out.print("   ");

        int colStart = whitePerspective ? 1 : 8;
        int colEnd = whitePerspective ? 8 : 1;
        int colStep = whitePerspective ? 1 : -1;

        for (int col = colStart;
             whitePerspective ? col <= colEnd : col >= colEnd;
             col += colStep) {

            char file = (char) ('a' + col - 1);
            System.out.print(" " + file + " ");
        }

        System.out.println();
    }

    private String getPieceSymbol(ChessPiece piece) {
        if (piece == null) {
            return EscapeSequences.EMPTY;
        }
        boolean isWhite = piece.getTeamColor() == chess.ChessGame.TeamColor.WHITE;

        return switch (piece.getPieceType()) {
            case KING -> isWhite
                    ? EscapeSequences.WHITE_KING
                    : EscapeSequences.BLACK_KING;
            case QUEEN -> isWhite
                    ? EscapeSequences.WHITE_QUEEN
                    : EscapeSequences.BLACK_QUEEN;
            case ROOK -> isWhite
                    ? EscapeSequences.WHITE_ROOK
                    : EscapeSequences.BLACK_ROOK;
            case BISHOP -> isWhite
                    ? EscapeSequences.WHITE_BISHOP
                    : EscapeSequences.BLACK_BISHOP;
            case KNIGHT -> isWhite
                    ? EscapeSequences.WHITE_KNIGHT
                    : EscapeSequences.BLACK_KNIGHT;
            case PAWN -> isWhite
                    ? EscapeSequences.WHITE_PAWN
                    : EscapeSequences.BLACK_PAWN;
        };
    }
}