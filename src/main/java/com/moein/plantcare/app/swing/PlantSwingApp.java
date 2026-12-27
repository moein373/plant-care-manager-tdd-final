package com.moein.plantcare.app.swing;

import java.awt.EventQueue;
import java.util.concurrent.Callable;

import com.mongodb.client.MongoClients;
import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;
import com.moein.plantcare.view.swing.PlantSwingView;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(mixinStandardHelpOptions = true)
public class PlantSwingApp implements Callable<Void> {

	@Option(names = { "--mongo-host" }, description = "MongoDB host address")
	private String mongoHost = "localhost";

	@Option(names = { "--mongo-port" }, description = "MongoDB host port")
	private int mongoPort = 27017;

	@Option(names = { "--db-name" }, description = "Database name")
	private String databaseName = "plantcare";

	@Option(names = { "--db-collection" }, description = "Collection name")
	private String collectionName = "plant";

	public static void main(String[] args) {
		new CommandLine(new PlantSwingApp()).execute(args);
	}

	// the MongoDB client must stay open for the whole application
	@SuppressWarnings("resource")
	@Override
	public Void call() throws Exception {
		EventQueue.invokeLater(() -> {
			PlantMongoRepository plantRepository = new PlantMongoRepository(
					MongoClients.create("mongodb://" + mongoHost + ":" + mongoPort), databaseName, collectionName);
			PlantSwingView plantView = new PlantSwingView();
			PlantController plantController = new PlantController(plantView, plantRepository);
			plantView.setPlantController(plantController);
			plantView.setVisible(true);
			plantController.allPlants();
		});
		return null;
	}

}