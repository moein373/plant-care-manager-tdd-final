package com.moein.plantcare.app.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.swing.launcher.ApplicationLauncher.application;
import static org.awaitility.Awaitility.await;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import javax.swing.JFrame;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.bson.Document;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.GenericContainer;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.model.Filters;

@RunWith(GUITestRunner.class)
public class PlantSwingAppE2E extends AssertJSwingJUnitTestCase {

	@SuppressWarnings({ "rawtypes", "resource" })
	@ClassRule
	public static final GenericContainer mongo = new GenericContainer("mongo:7.0").withExposedPorts(27017);

	private static final String DB_NAME = "test-db";
	private static final String COLLECTION_NAME = "test-collection";

	private static final String PLANT_FIXTURE_1_ID = "1";
	private static final String PLANT_FIXTURE_1_NAME = "first plant";
	private static final String PLANT_FIXTURE_2_ID = "2";
	private static final String PLANT_FIXTURE_2_NAME = "second plant";

	private MongoClient mongoClient;

	private FrameFixture window;

	@Override
	protected void onSetUp() {
		String containerHost = mongo.getHost();
		Integer mappedPort = mongo.getMappedPort(27017);
		mongoClient = MongoClients.create("mongodb://" + containerHost + ":" + mappedPort);
		// always start with an empty database
		mongoClient.getDatabase(DB_NAME).drop();
		addTestPlantToDatabase(PLANT_FIXTURE_1_ID, PLANT_FIXTURE_1_NAME);
		addTestPlantToDatabase(PLANT_FIXTURE_2_ID, PLANT_FIXTURE_2_NAME);
		application("com.moein.plantcare.app.swing.PlantSwingApp").withArgs("--mongo-host=" + containerHost,
				"--mongo-port=" + mappedPort.toString(), "--db-name=" + DB_NAME, "--db-collection=" + COLLECTION_NAME)
				.start();
		window = WindowFinder.findFrame(new GenericTypeMatcher<JFrame>(JFrame.class) {
			@Override
			protected boolean isMatching(JFrame frame) {
				return "Plant View".equals(frame.getTitle()) && frame.isShowing();
			}
		}).using(robot());
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	private void addTestPlantToDatabase(String id, String name) {
		mongoClient.getDatabase(DB_NAME).getCollection(COLLECTION_NAME)
				.insertOne(new Document().append("id", id).append("name", name).append("location", "kitchen")
						.append("wateringIntervalDays", 3).append("lastWateredDate", "2026-12-20"));
	}

	private void removeTestPlantFromDatabase(String id) {
		mongoClient.getDatabase(DB_NAME).getCollection(COLLECTION_NAME).deleteOne(Filters.eq("id", id));
	}

	@Test
	@GUITest
	public void testOnStartAllDatabaseElementsAreShown() {
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents())
						.anySatisfy(e -> assertThat(e).contains(PLANT_FIXTURE_1_ID, PLANT_FIXTURE_1_NAME))
						.anySatisfy(e -> assertThat(e).contains(PLANT_FIXTURE_2_ID, PLANT_FIXTURE_2_NAME)));
	}

	@Test
	@GUITest
	public void testAddButtonSuccess() {
		window.textBox("idTextBox").enterText("10");
		window.textBox("nameTextBox").enterText("new plant");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalTextBox").enterText("3");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-20");
		window.button(JButtonMatcher.withText("Add")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list("plantList").contents())
				.anySatisfy(e -> assertThat(e).contains("10", "new plant")));
	}

	@Test
	@GUITest
	public void testAddButtonError() {
		window.textBox("idTextBox").enterText(PLANT_FIXTURE_1_ID);
		window.textBox("nameTextBox").enterText("new one");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalTextBox").enterText("3");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-20");
		window.button(JButtonMatcher.withText("Add")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.label("errorMessageLabel").text())
				.contains(PLANT_FIXTURE_1_ID, PLANT_FIXTURE_1_NAME));
	}

	@Test
	@GUITest
	public void testDeleteButtonSuccess() {
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents()).hasSize(2));
		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(window.list("plantList").contents()).noneMatch(e -> e.contains(PLANT_FIXTURE_1_NAME)));
	}

	@Test
	@GUITest
	public void testDeleteButtonError() {
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents()).hasSize(2));
		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));
		removeTestPlantFromDatabase(PLANT_FIXTURE_1_ID);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.label("errorMessageLabel").text())
				.contains(PLANT_FIXTURE_1_ID, PLANT_FIXTURE_1_NAME));
	}

	@Test
	@GUITest
	public void testWaterButtonSuccess() {
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents()).hasSize(2));
		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));
		window.button(JButtonMatcher.withText("Water Selected")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list("plantList").contents())
				.anySatisfy(e -> assertThat(e).contains(PLANT_FIXTURE_1_NAME, LocalDate.now().toString())));
	}

	@Test
	@GUITest
	public void testWaterButtonError() {
		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents()).hasSize(2));
		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));
		removeTestPlantFromDatabase(PLANT_FIXTURE_1_ID);
		window.button(JButtonMatcher.withText("Water Selected")).click();
		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.label("errorMessageLabel").text())
				.contains(PLANT_FIXTURE_1_ID, PLANT_FIXTURE_1_NAME));
	}

}
