package game.model;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileManager {

    public static void saveGameState(Board board, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("{\n");
            writer.write("  \"rows\": " + board.getRowCount() + ",\n");
            writer.write("  \"cols\": " + board.getColCount() + ",\n");
            writer.write("  \"tiles\": [\n");

            boolean first = true;
            for (int r = 0; r < board.getRowCount(); r++) {
                for (int c = 0; c < board.getColCount(); c++) {
                    Tile tile = board.getTile(r, c);
                    if (tile.getColor() != TileColor.EMPTY || tile.isEndpoint()) {
                        if (!first) writer.write(",\n");
                        writer.write(String.format(
                                "    {\"r\": %d, \"c\": %d, \"color\": \"%s\", \"isEndpoint\": %b}",
                                r, c, tile.getColor().name(), tile.isEndpoint()
                        ));
                        first = false;
                    }
                }
            }
            writer.write("\n  ]\n}");
        }
    }

    public static Board loadGameState(String filePath) throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(filePath)));

        int rows = extractInt(content, "\"rows\":\\s*(\\d+)");
        int cols = extractInt(content, "\"cols\":\\s*(\\d+)");

        Board board = new Board(rows, cols);

        Pattern pattern = Pattern.compile("\\{\"r\":\\s*(\\d+),\\s*\"c\":\\s*(\\d+),\\s*\"color\":\\s*\"([A-Z_]+)\",\\s*\"isEndpoint\":\\s*(true|false)}");
        Matcher matcher = pattern.matcher(content);

        while (matcher.find()) {
            int r = Integer.parseInt(matcher.group(1));
            int c = Integer.parseInt(matcher.group(2));
            TileColor color = TileColor.valueOf(matcher.group(3));
            boolean isEndpoint = Boolean.parseBoolean(matcher.group(4));

            board.setTile(r, c, color, isEndpoint);
        }

        return board;
    }

    private static int extractInt(String json, String regex) {
        Matcher m = Pattern.compile(regex).matcher(json);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        throw new IllegalArgumentException("Błąd parsowania JSON: brak dopasowania dla " + regex);
    }

    /**
     * Eksportujemy czystą planszę do pliku HTML przygotowanego do druku
     */
    public static void exportForPrint(Board board, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("<!DOCTYPE html>\n<html>\n<head>\n");
            writer.write("<meta charset=\"UTF-8\">\n");
            writer.write("<title>Numberlink - Aktualny stan planszy</title>\n");
            writer.write("<style>\n");

            writer.write("  body { font-family: Arial, sans-serif; text-align: center; margin-top: 50px; -webkit-print-color-adjust: exact; print-color-adjust: exact; }\n");
            writer.write("  table { margin: 0 auto; border-collapse: collapse; }\n");
            writer.write("  td { width: 60px; height: 60px; border: 2px solid #333; text-align: center; font-size: 24px; font-weight: bold; position: relative; }\n");
            writer.write("  .endpoint { width: 44px; height: 44px; border-radius: 50%; margin: 0 auto; display: flex; align-items: center; justify-content: center; color: #fff; text-shadow: 1px 1px 2px #000; }\n");

            writer.write("  .path { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; opacity: 0.85; }\n");
            writer.write("  @media print { .no-print { display: none; } }\n");
            writer.write("</style>\n");
            writer.write("</head>\n<body>\n");

            writer.write("<h2>Plansza Numberlink</h2>\n");
            writer.write("<p class=\"no-print\"><button onclick=\"window.print()\" style=\"padding: 10px 20px; font-size: 16px; cursor: pointer;\">Drukuj / Zapisz jako PDF</button></p>\n");

            writer.write("<table>\n");
            for (int r = 0; r < board.getRowCount(); r++) {
                writer.write("  <tr>\n");
                for (int c = 0; c < board.getColCount(); c++) {
                    Tile tile = board.getTile(r, c);


                    if (tile.getColor() != TileColor.EMPTY) {
                        String hexColor = tile.getColor().getHexCode();
                        char symbol = tile.getColor().getSymbol();

                        if (tile.isEndpoint()) {

                            writer.write(String.format("    <td><div class=\"endpoint\" style=\"background-color: %s;\">%c</div></td>\n", hexColor, symbol));
                        } else {

                            writer.write(String.format("    <td style=\"background-color: %s; color: rgba(0,0,0,0.15);\">%c</td>\n", hexColor, symbol));
                        }
                    } else {

                        writer.write("    <td></td>\n");
                    }
                }
                writer.write("  </tr>\n");
            }
            writer.write("</table>\n");

            writer.write("<br><p style=\"font-size: 14px; color: #555;\">Wygenerowano z aktualnego stanu rozgrywki.</p>\n");
            writer.write("</body>\n</html>\n");
        }
    }


}