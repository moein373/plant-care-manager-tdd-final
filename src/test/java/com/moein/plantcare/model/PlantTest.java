package com.moein.plantcare.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.Test;

public class PlantTest {

	@Test
	public void testGettersAndSetters() {
		Plant plant = new Plant();
		plant.setId("1");
		plant.setName("Rose");
		plant.setLocation("Balcony");
		plant.setWateringIntervalDays(3);
		plant.setLastWateredDate(LocalDate.of(2026, 12, 20));

		assertThat(plant.getId()).isEqualTo("1");
		assertThat(plant.getName()).isEqualTo("Rose");
		assertThat(plant.getLocation()).isEqualTo("Balcony");
		assertThat(plant.getWateringIntervalDays()).isEqualTo(3);
		assertThat(plant.getLastWateredDate()).isEqualTo(LocalDate.of(2026, 12, 20));
	}

	@Test
	public void testEqualsAndHashCode() {
		Plant plant = new Plant("1", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 20));
		Plant samePlant = new Plant("1", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 20));

		assertThat(plant).isEqualTo(plant);
		assertThat(plant).isEqualTo(samePlant);
		assertThat(plant.hashCode()).isEqualTo(samePlant.hashCode());
		assertThat(plant).isNotEqualTo(null);
		assertThat(plant).isNotEqualTo("a string");
		assertThat(plant).isNotEqualTo(new Plant("2", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 20)));
		assertThat(plant).isNotEqualTo(new Plant("1", "Tulip", "Balcony", 3, LocalDate.of(2026, 12, 20)));
		assertThat(plant).isNotEqualTo(new Plant("1", "Rose", "Garden", 3, LocalDate.of(2026, 12, 20)));
		assertThat(plant).isNotEqualTo(new Plant("1", "Rose", "Balcony", 5, LocalDate.of(2026, 12, 20)));
		assertThat(plant).isNotEqualTo(new Plant("1", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 21)));
	}

	@Test
	public void testToString() {
		Plant plant = new Plant("1", "Rose", "Balcony", 3, LocalDate.of(2026, 12, 20));

		assertThat(plant.toString()).isEqualTo(
				"Plant [id=1, name=Rose, location=Balcony, wateringIntervalDays=3, lastWateredDate=2026-12-20]");
	}

}