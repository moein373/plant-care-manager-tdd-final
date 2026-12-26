package com.moein.plantcare.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.swing.timing.Pause.pause;
import static org.assertj.swing.timing.Timeout.timeout;
import static org.awaitility.Awaitility.await;

import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.assertj.swing.timing.Condition;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

@RunWith(GUITestRunner.class)
public class PlantSwingViewIT extends AssertJSwingJUnitTestCase {

	private static final long TIMEOUT = 5000;

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient mongoClient;

	private FrameFixture window;
	private PlantSwingView plantSwingView;
	private PlantController plantController;
	private PlantMongoRepository plantRepository;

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

	@Override
	protected void onSetUp() {
		mongoClient = MongoClients.create("mongodb://" + serverAddress.getHostString() + ":" + serverAddress.getPort());
		plantRepository = new PlantMongoRepository(mongoClient);
		// explicit empty the database through the repository
		for (Plant plant : plantRepository.findAll()) {
			plantRepository.delete(plant.getId());
		}
		GuiActionRunner.execute(() -> {
			plantSwingView = new PlantSwingView();
			plantController = new PlantController(plantSwingView, plantRepository);
			plantSwingView.setPlantController(plantController);
			return plantSwingView;
		});
		window = new FrameFixture(robot(), plantSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	@GUITest
	public void testAllPlants() {
		Plant plant1 = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		Plant plant2 = new Plant("2", "test2", "balcony", 7, LocalDate.of(2026, 12, 21));
		plantRepository.save(plant1);
		plantRepository.save(plant2);
		GuiActionRunner.execute(() -> plantController.allPlants());
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list("plantList").contents())
				.containsExactly(plant1.toString(), plant2.toString()));
	}

	@Test
	@GUITest
	public void testAddButtonSuccess() {
		window.textBox("idTextBox").enterText("1");
		window.textBox("nameTextBox").enterText("test1");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalTextBox").enterText("3");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-20");
		window.button(JButtonMatcher.withText("Add")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list("plantList").contents())
				.containsExactly(new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20)).toString()));
	}

	@Test
	@GUITest
	public void testAddButtonError() {
		Plant existingPlant = new Plant("1", "existing", "kitchen", 3, LocalDate.of(2026, 12, 20));
		plantRepository.save(existingPlant);
		window.textBox("idTextBox").enterText("1");
		window.textBox("nameTextBox").enterText("test1");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalTextBox").enterText("3");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-20");
		window.button(JButtonMatcher.withText("Add")).click();
		pause(new Condition("Error label to contain text") {
			@Override
			public boolean test() {
				return !window.label("errorMessageLabel").text().trim().isEmpty();
			}
		}, timeout(TIMEOUT));
		assertThat(window.list("plantList").contents()).isEmpty();
		window.label("errorMessageLabel").requireText("Already existing plant with id 1: " + existingPlant);
	}

	@Test
	@GUITest
	public void testDeleteButtonSuccess() {
		GuiActionRunner.execute(
				() -> plantController.newPlant(new Plant("1", "toremove", "kitchen", 3, LocalDate.of(2026, 12, 20))));
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents()).hasSize(1));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents()).isEmpty());
	}

	@Test
	@GUITest
	public void testDeleteButtonError() {
		Plant plant = new Plant("1", "non existent", "kitchen", 3, LocalDate.of(2026, 12, 20));
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel().addElement(plant));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		pause(new Condition("Error label to contain text") {
			@Override
			public boolean test() {
				return !window.label("errorMessageLabel").text().trim().isEmpty();
			}
		}, timeout(TIMEOUT));
		assertThat(window.list("plantList").contents()).containsExactly(plant.toString());
		window.label("errorMessageLabel").requireText("No existing plant with id 1: " + plant);
	}

	@Test
	@GUITest
	public void testWaterButtonSuccess() {
		Plant plant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		GuiActionRunner.execute(() -> plantController.newPlant(plant));
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents()).hasSize(1));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Water Selected")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list("plantList").contents())
				.containsExactly(new Plant("1", "test1", "kitchen", 3, LocalDate.now()).toString()));
	}

	@Test
	@GUITest
	public void testWaterButtonError() {
		Plant plant = new Plant("1", "non existent", "kitchen", 3, LocalDate.of(2026, 12, 20));
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel().addElement(plant));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Water Selected")).click();
		pause(new Condition("Error label to contain text") {
			@Override
			public boolean test() {
				return !window.label("errorMessageLabel").text().trim().isEmpty();
			}
		}, timeout(TIMEOUT));
		assertThat(window.list("plantList").contents()).containsExactly(plant.toString());
		window.label("errorMessageLabel").requireText("No existing plant with id 1: " + plant);
	}

}