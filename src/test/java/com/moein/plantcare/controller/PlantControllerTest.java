package com.moein.plantcare.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.ignoreStubs;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.PlantRepository;
import com.moein.plantcare.view.PlantView;

public class PlantControllerTest {

	@Mock
	private PlantRepository plantRepository;

	@Mock
	private PlantView plantView;

	@InjectMocks
	private PlantController plantController;

	private AutoCloseable closeable;

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testAllPlants() {
		Plant plant1 = new Plant("1", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 20));
		Plant plant2 = new Plant("2", "Cactus", "Kitchen", 14, LocalDate.of(2026, 12, 1));
		when(plantRepository.findAll()).thenReturn(Arrays.asList(plant1, plant2));

		plantController.allPlants();

		verify(plantView).showAllPlants(Arrays.asList(plant1, plant2));
	}

	@Test
	public void testNewPlantWhenPlantDoesNotAlreadyExist() {
		Plant plant = new Plant("1", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 20));
		when(plantRepository.findById("1")).thenReturn(null);

		plantController.newPlant(plant);

		InOrder inOrder = inOrder(plantRepository, plantView);
		inOrder.verify(plantRepository).save(plant);
		inOrder.verify(plantView).plantAdded(plant);
	}

	@Test
	public void testNewPlantWhenPlantAlreadyExists() {
		Plant plantToAdd = new Plant("1", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 20));
		Plant existingPlant = new Plant("1", "Tulip", "Garden", 5, LocalDate.of(2026, 12, 18));
		when(plantRepository.findById("1")).thenReturn(existingPlant);

		plantController.newPlant(plantToAdd);

		verify(plantView).showError("Already existing plant with id 1", existingPlant);
		verifyNoMoreInteractions(ignoreStubs(plantRepository));
	}

	@Test
	public void testDeletePlantWhenPlantExists() {
		Plant plantToDelete = new Plant("1", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 20));
		when(plantRepository.findById("1")).thenReturn(plantToDelete);

		plantController.deletePlant(plantToDelete);

		InOrder inOrder = inOrder(plantRepository, plantView);
		inOrder.verify(plantRepository).delete("1");
		inOrder.verify(plantView).plantRemoved(plantToDelete);
	}

	@Test
	public void testDeletePlantWhenPlantDoesNotExist() {
		Plant plant = new Plant("1", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 20));
		when(plantRepository.findById("1")).thenReturn(null);

		plantController.deletePlant(plant);

		verify(plantView).showError("No existing plant with id 1", plant);
		verifyNoMoreInteractions(ignoreStubs(plantRepository));
	}

	@Test
	public void testWaterPlantWhenPlantExists() {
		Plant plant = new Plant("1", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 20));
		when(plantRepository.findById("1")).thenReturn(plant);
		when(plantRepository.findAll()).thenReturn(Arrays.asList(plant));

		plantController.waterPlant(plant);

		assertThat(plant.getLastWateredDate()).isEqualTo(LocalDate.now());
		InOrder inOrder = inOrder(plantRepository, plantView);
		inOrder.verify(plantRepository).save(plant);
		inOrder.verify(plantView).showAllPlants(Arrays.asList(plant));
	}

	@Test
	public void testWaterPlantWhenPlantDoesNotExist() {
		Plant plant = new Plant("1", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 20));
		when(plantRepository.findById("1")).thenReturn(null);

		plantController.waterPlant(plant);

		verify(plantView).showError("No existing plant with id 1", plant);
		verifyNoMoreInteractions(ignoreStubs(plantRepository));
	}

}