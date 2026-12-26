package com.moein.plantcare.view.swing;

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

}