package com.moein.plantcare.view.swing;

import static java.util.Arrays.asList;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.assertj.swing.timing.Pause;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;

@RunWith(GUITestRunner.class)
public class PlantSwingViewTest extends AssertJSwingJUnitTestCase {

	private FrameFixture window;
	private PlantSwingView plantSwingView;
	private AutoCloseable closeable;

	@Mock
	private PlantController plantController;

	@Override
	protected void onSetUp() {
		closeable = MockitoAnnotations.openMocks(this);
		GuiActionRunner.execute(() -> {
			plantSwingView = new PlantSwingView();
			plantSwingView.setPlantController(plantController);
			return plantSwingView;
		});
		window = new FrameFixture(robot(), plantSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() throws Exception {
		closeable.close();
	}

	@Test
	public void testControlsInitialStates() {
		window.label(JLabelMatcher.withText("id"));
		window.textBox("idTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("name"));
		window.textBox("nameTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("location"));
		window.textBox("locationTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("watering interval"));
		window.textBox("wateringIntervalTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("last watered date"));
		window.textBox("lastWateredDateTextBox").requireEnabled();
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.list("plantList");
		window.button(JButtonMatcher.withText("Delete Selected")).requireDisabled();
		window.button(JButtonMatcher.withText("Water Selected")).requireDisabled();
		window.label("errorMessageLabel").requireText(" ");
		Pause.pause(100);
	}

	@Test
	public void testAddButtonShouldBeEnabledOnlyWhenAllFieldsAreFilled() {
		window.textBox("idTextBox").enterText("1");
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.textBox("nameTextBox").enterText("test1");
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.textBox("locationTextBox").enterText("kitchen");
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.textBox("wateringIntervalTextBox").enterText("3");
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.textBox("lastWateredDateTextBox").enterText("2026-12-20");
		window.button(JButtonMatcher.withText("Add")).requireEnabled();
	}

	@Test
	public void testWhenAnyFieldIsBlankThenAddButtonShouldBeDisabled() {
		window.textBox("idTextBox").enterText(" ");
		window.textBox("nameTextBox").enterText("test1");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalTextBox").enterText("3");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-20");
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
	}

	@Test
	public void testWhenWateringIntervalIsNotANumberThenAddButtonShouldBeDisabled() {
		window.textBox("idTextBox").enterText("1");
		window.textBox("nameTextBox").enterText("test1");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalTextBox").enterText("three");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-20");
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
	}

	@Test
	public void testWhenLastWateredDateIsNotValidThenAddButtonShouldBeDisabled() {
		window.textBox("idTextBox").enterText("1");
		window.textBox("nameTextBox").enterText("test1");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalTextBox").enterText("3");
		window.textBox("lastWateredDateTextBox").enterText("20-12-2026");
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
	}

	@Test
	public void testDeleteAndWaterButtonsShouldBeEnabledOnlyWhenAPlantIsSelected() {
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel()
				.addElement(new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20))));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).requireEnabled();
		window.button(JButtonMatcher.withText("Water Selected")).requireEnabled();
		window.list("plantList").clearSelection();
		window.button(JButtonMatcher.withText("Delete Selected")).requireDisabled();
		window.button(JButtonMatcher.withText("Water Selected")).requireDisabled();
	}

	@Test
	public void testShowAllPlants() {
		Plant plant1 = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		Plant plant2 = new Plant("2", "test2", "balcony", 7, LocalDate.of(2026, 12, 21));
		GuiActionRunner.execute(() -> plantSwingView.showAllPlants(asList(plant1, plant2)));
		String[] listContents = window.list("plantList").contents();
		org.assertj.core.api.Assertions.assertThat(listContents).containsExactly(plant1.toString(), plant2.toString());
	}

	@Test
	public void testPlantAdded() {
		Plant plant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		GuiActionRunner.execute(() -> plantSwingView.plantAdded(plant));
		String[] listContents = window.list("plantList").contents();
		org.assertj.core.api.Assertions.assertThat(listContents).containsExactly(plant.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	public void testPlantRemoved() {
		Plant plant1 = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		Plant plant2 = new Plant("2", "test2", "balcony", 7, LocalDate.of(2026, 12, 21));
		GuiActionRunner.execute(() -> {
			plantSwingView.getListPlantsModel().addElement(plant1);
			plantSwingView.getListPlantsModel().addElement(plant2);
		});
		GuiActionRunner.execute(() -> plantSwingView.plantRemoved(plant1));
		String[] listContents = window.list("plantList").contents();
		org.assertj.core.api.Assertions.assertThat(listContents).containsExactly(plant2.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	public void testPlantUpdated() {
		Plant plant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		Plant updatedPlant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 26));
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel().addElement(plant));
		GuiActionRunner.execute(() -> plantSwingView.plantUpdated(updatedPlant));
		String[] listContents = window.list("plantList").contents();
		org.assertj.core.api.Assertions.assertThat(listContents).containsExactly(updatedPlant.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	public void testShowError() {
		Plant plant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		GuiActionRunner.execute(() -> plantSwingView.showError("Already existing plant with id 1", plant));
		window.label("errorMessageLabel").requireText("Already existing plant with id 1");
	}

	@Test
	public void testAddButtonShouldDelegateToPlantController() {
		window.textBox("idTextBox").enterText("1");
		window.textBox("nameTextBox").enterText("test1");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalTextBox").enterText("3");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-20");
		window.button(JButtonMatcher.withText("Add")).click();
		verify(plantController).newPlant(new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20)));
	}

	@Test
	public void testDeleteButtonShouldDelegateToPlantController() {
		Plant plant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel().addElement(plant));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		verify(plantController).deletePlant(plant);
	}

	@Test
	public void testWaterButtonShouldDelegateToPlantController() {
		Plant plant = new Plant("1", "test1", "kitchen", 3, LocalDate.of(2026, 12, 20));
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel().addElement(plant));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Water Selected")).click();
		verify(plantController).waterPlant(plant);
	}

}