package ru.mipt.bit.platformer.level;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.GridPoint2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


public class FileLevelLoader implements LevelLoader {

    private static final char PLAYER_CHAR = 'X';
    private static final char TREE_CHAR = 'T';

    private final String filePath;

    public FileLevelLoader(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public LevelData load() {
        GridPoint2 playerStart = null;
        List<GridPoint2> obstacles = new ArrayList<>();
        List<String> lines = readAllLines();

        int height = lines.size();
        for (int y_file = 0; y_file < height; y_file++) {
            String line = lines.get(y_file);
            int width = line.length();
            for (int x_file = 0; x_file < width; x_file++) {

                int gameY = (height - 1) - y_file;

                char c = line.charAt(x_file);
                if (c == PLAYER_CHAR) {
                    playerStart = new GridPoint2(x_file, gameY);
                } else if (c == TREE_CHAR) {
                    obstacles.add(new GridPoint2(x_file, gameY));
                }
            }
        }

        if (playerStart == null) {
            playerStart = new GridPoint2(1, 1);
        }

        return new LevelData(playerStart, obstacles);
    }

    private List<String> readAllLines() {
        List<String> lines = new ArrayList<>();
        FileHandle file = Gdx.files.internal(filePath);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.read(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return lines;
    }
}