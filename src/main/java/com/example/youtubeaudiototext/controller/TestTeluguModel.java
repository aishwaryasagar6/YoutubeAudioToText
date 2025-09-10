package com.example.youtubeaudiototext.controller;

import org.vosk.Model;

public class TestTeluguModel {
	  public static void main(String[] args) throws Exception {
	        String path = "models/vosk-model-small-te-0.42";
	        System.out.println("Loading model: " + path);
	        Model model = new Model(path);
	        System.out.println("Telugu model loaded successfully!");
	    }
}
