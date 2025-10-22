package com.chesssi.engine;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class StockfishEngine {
    private Process process;
    private BufferedReader reader;
    private BufferedWriter writer;
    private int skillLevel = 10; // 0-20
    private final String enginePath;
    
    public StockfishEngine(String enginePath) {
        this.enginePath = enginePath;
    }
    
    public void start() throws IOException {
        ProcessBuilder pb = new ProcessBuilder(enginePath);
        process = pb.start();
        reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
        
        // Wait for UCI
        sendCommand("uci");
        waitForReady();
        sendCommand("isready");
        waitForReady();
    }
    
    public void stop() {
        try {
            if (writer != null) {
                sendCommand("quit");
                writer.close();
            }
            if (reader != null) {
                reader.close();
            }
            if (process != null) {
                process.destroy();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void setSkillLevel(int level) {
        this.skillLevel = Math.max(0, Math.min(20, level));
        try {
            sendCommand("setoption name Skill Level value " + skillLevel);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public String getBestMove(String position, List<String> moves, int timeMs) {
        try {
            // Set position
            StringBuilder posCommand = new StringBuilder("position startpos");
            if (!moves.isEmpty()) {
                posCommand.append(" moves");
                for (String move : moves) {
                    posCommand.append(" ").append(move);
                }
            }
            sendCommand(posCommand.toString());
            
            // Calculate best move
            sendCommand("go movetime " + timeMs);
            
            // Read response
            String line;
            String bestMove = null;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("bestmove")) {
                    String[] parts = line.split(" ");
                    if (parts.length >= 2) {
                        bestMove = parts[1];
                    }
                    break;
                }
            }
            
            return bestMove;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private void sendCommand(String command) throws IOException {
        writer.write(command + "\n");
        writer.flush();
    }
    
    private void waitForReady() throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.equals("uciok") || line.equals("readyok")) {
                break;
            }
        }
    }
    
    public boolean isRunning() {
        return process != null && process.isAlive();
    }
}
