package com.moein.plantcare.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.GenericContainer;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;

@RunWith(GUITestRunner.class)
public class ModelViewControllerIT extends AssertJSwingJUnitTestCase {

	@SuppressWarnings({ "rawtypes", "resource" })
	@ClassRule
	public static final GenericContainer mongo = new GenericContainer("mongo:7.0").withExposedPorts(27017);

	private MongoClient mongoClient;

	private FrameFixture window;
	private PlantController plantController;
	private PlantMongoRepository plantRepository;

	@Override
	protected void onSetUp() {
		mongoClient = MongoClients.create("mongodb://" + mongo.getHost() + ":" + mongo.getMappedPort(27017));
		plantRepository = new PlantMongoRepository(mongoClient);
		// explicit empty the database through the repository
		for (Plant plant : plantRepository.findAll()) {
			plantRepository.delete(plant.getId());
		}
		window = new FrameFixture(robot(), GuiActionRunner.execute(() -> {
			PlantSwingView plantSwingView = new PlantSwingView();
			plantController = new PlantController(plantSwingView, plantRepository);
			plantSwingView.setPlantController(plantController);
			return plantSwingView;
		}));
		window.show();
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	public void testAddPlant() {
		window.textBox("idTextBox").enterText("1");
		window.textBox("nameTextBox").enterText("test1");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalTextBox").enterText("3");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-20");
		window.button(JButtonMatcher.withText("Add")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(plantRepository.findById("1"))
				.isEqualTo(new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20))));
	}

	@Test
	public void testDeletePlant() {
		plantRepository.save(new Plant("99", "existing", "kitchen", 3, LocalDate.of(2026, 12, 20)));
		GuiActionRunner.execute(() -> plantController.allPlants());
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents()).hasSize(1));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(plantRepository.findById("99")).isNull());
	}

	@Test
	public void testWaterPlant() {
		plantRepository.save(new Plant("99", "existing", "kitchen", 3, LocalDate.of(2026, 12, 20)));
		GuiActionRunner.execute(() -> plantController.allPlants());
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents()).hasSize(1));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Water Selected")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(plantRepository.findById("99").getLastWateredDate()).isEqualTo(LocalDate.now()));
	}

}
