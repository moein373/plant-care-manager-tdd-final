package com.moein.plantcare.repository.mongo;

import java.util.Collections;
import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.PlantRepository;

public class PlantMongoRepository implements PlantRepository {

	public static final String PLANT_CARE_DB_NAME = "plantcare";
	public static final String PLANT_COLLECTION_NAME = "plant";

	private MongoCollection<Document> plantCollection;

	public PlantMongoRepository(MongoClient client) {
		plantCollection = client.getDatabase(PLANT_CARE_DB_NAME).getCollection(PLANT_COLLECTION_NAME);
	}

	@Override
	public List<Plant> findAll() {
		return Collections.emptyList();
	}

	@Override
	public Plant findById(String id) {
		return null;
	}

	@Override
	public void save(Plant plant) {
	}

	@Override
	public void delete(String id) {
	}

}