package com.moein.plantcare.repository.mongo;

import static com.moein.plantcare.repository.mongo.PlantMongoRepository.PLANT_CARE_DB_NAME;
import static com.moein.plantcare.repository.mongo.PlantMongoRepository.PLANT_COLLECTION_NAME;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.moein.plantcare.model.Plant;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

public class PlantMongoRepositoryTest {

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient client;
	private PlantMongoRepository plantRepository;
	private MongoCollection<Document> plantCollection;

	@BeforeClass
	public static void setupServer() {
		server = new MongoServer(new MemoryBackend());
		// bind on a random local port
		serverAddress = server.bind();
	}

	@AfterClass
	public static void shutdownServer() {
		server.shutdown();
	}

	@Before
	public void setup() {
		client = MongoClients.create("mongodb://" + serverAddress.getHostString() + ":" + serverAddress.getPort());
		plantRepository = new PlantMongoRepository(client);
		MongoDatabase database = client.getDatabase(PLANT_CARE_DB_NAME);
		// make sure we always start with a clean database
		database.drop();
		plantCollection = database.getCollection(PLANT_COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testFindAllWhenDatabaseIsEmpty() {
		assertThat(plantRepository.findAll()).isEmpty();
	}

	@Test
	public void testFindAllWhenDatabaseIsNotEmpty() {
		addTestPlantToDatabase("1", "test1", "kitchen", 3, "2026-12-20");
		addTestPlantToDatabase("2", "test2", "balcony", 7, "2026-12-21");
		assertThat(plantRepository.findAll()).containsExactly(
				new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20)),
				new Plant("2", "test2", "balcony", 7, LocalDate.of(2026, 12, 21)));
	}

	@Test
	public void testFindByIdNotFound() {
		assertThat(plantRepository.findById("1")).isNull();
	}

	@Test
	public void testFindByIdFound() {
		addTestPlantToDatabase("1", "test1", "kitchen", 3, "2026-12-20");
		addTestPlantToDatabase("2", "test2", "balcony", 7, "2026-12-21");
		assertThat(plantRepository.findById("2"))
				.isEqualTo(new Plant("2", "test2", "balcony", 7, LocalDate.of(2026, 12, 21)));
	}

	@Test
	public void testSave() {
		Plant plant = new Plant("1", "added plant", "kitchen", 3, LocalDate.of(2026, 12, 20));
		plantRepository.save(plant);
		assertThat(readAllPlantsFromDatabase()).containsExactly(plant);
	}

	@Test
	public void testSaveExistingPlant() {
		addTestPlantToDatabase("1", "test1", "kitchen", 3, "2026-12-20");
		Plant updatedPlant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 26));
		plantRepository.save(updatedPlant);
		assertThat(readAllPlantsFromDatabase()).containsExactly(updatedPlant);
	}

	@Test
	public void testDelete() {
		addTestPlantToDatabase("1", "test1", "kitchen", 3, "2026-12-20");
		plantRepository.delete("1");
		assertThat(readAllPlantsFromDatabase()).isEmpty();
	}

	private void addTestPlantToDatabase(String id, String name, String location, int wateringIntervalDays,
			String lastWateredDate) {
		plantCollection.insertOne(new Document().append("id", id).append("name", name).append("location", location)
				.append("wateringIntervalDays", wateringIntervalDays).append("lastWateredDate", lastWateredDate));
	}

	private List<Plant> readAllPlantsFromDatabase() {
		return StreamSupport.stream(plantCollection.find().spliterator(), false)
				.map(d -> new Plant("" + d.get("id"), "" + d.get("name"), "" + d.get("location"),
						d.getInteger("wateringIntervalDays"), LocalDate.parse("" + d.get("lastWateredDate"))))
				.collect(Collectors.toList());
	}

}