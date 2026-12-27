package com.moein.plantcare.controller;

import static com.moein.plantcare.repository.mongo.PlantMongoRepository.PLANT_CARE_DB_NAME;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testcontainers.containers.GenericContainer;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.PlantRepository;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;
import com.moein.plantcare.view.PlantView;

public class PlantControllerIT {

	@SuppressWarnings({ "rawtypes", "resource" })
	@ClassRule
	public static final GenericContainer mongo = new GenericContainer("mongo:7.0").withExposedPorts(27017);

	@Mock
	private PlantView plantView;

	private MongoClient client;
	private PlantRepository plantRepository;
	private PlantController plantController;
	private AutoCloseable closeable;

	@Before
	public void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		client = MongoClients.create("mongodb://" + mongo.getHost() + ":" + mongo.getMappedPort(27017));
		plantRepository = new PlantMongoRepository(client);
		// make sure we always start with a clean database
		client.getDatabase(PLANT_CARE_DB_NAME).drop();
		plantController = new PlantController(plantView, plantRepository);
	}

	@After
	public void tearDown() throws Exception {
		client.close();
		closeable.close();
	}

	@Test
	public void testAllPlants() {
		Plant plant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		plantRepository.save(plant);
		plantController.allPlants();
		verify(plantView).showAllPlants(asList(plant));
	}

	@Test
	public void testNewPlant() {
		Plant plant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		plantController.newPlant(plant);
		verify(plantView).plantAdded(plant);
		assertThat(plantRepository.findAll()).containsExactly(plant);
	}

	@Test
	public void testDeletePlant() {
		Plant plant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		plantRepository.save(plant);
		plantController.deletePlant(plant);
		verify(plantView).plantRemoved(plant);
		assertThat(plantRepository.findAll()).isEmpty();
	}

	@Test
	public void testWaterPlant() {
		Plant plant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		plantRepository.save(plant);
		plantController.waterPlant(plant);
		verify(plantView).showAllPlants(asList(plant));
		assertThat(plantRepository.findById("1").getLastWateredDate()).isEqualTo(LocalDate.now());
	}

}
