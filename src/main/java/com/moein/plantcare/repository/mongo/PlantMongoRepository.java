package com.moein.plantcare.repository.mongo;

import static java.util.stream.Collectors.toList;
import static java.util.stream.StreamSupport.stream;

import java.time.LocalDate;
import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.PlantRepository;

public class PlantMongoRepository implements PlantRepository {

	public static final String PLANT_CARE_DB_NAME = "plantcare";
	public static final String PLANT_COLLECTION_NAME = "plant";

	private MongoCollection<Document> plantCollection;

	public PlantMongoRepository(MongoClient client) {
		this(client, PLANT_CARE_DB_NAME, PLANT_COLLECTION_NAME);
	}

	public PlantMongoRepository(MongoClient client, String databaseName, String collectionName) {
		plantCollection = client.getDatabase(databaseName).getCollection(collectionName);
	}

	@Override
	public List<Plant> findAll() {
		return stream(plantCollection.find().spliterator(), false).map(this::fromDocumentToPlant).collect(toList());
	}

	private Plant fromDocumentToPlant(Document d) {
		return new Plant("" + d.get("id"), "" + d.get("name"), "" + d.get("location"),
				d.getInteger("wateringIntervalDays"), LocalDate.parse("" + d.get("lastWateredDate")));
	}

	@Override
	public Plant findById(String id) {
		Document d = plantCollection.find(Filters.eq("id", id)).first();
		if (d != null)
			return fromDocumentToPlant(d);
		return null;
	}

	@Override
	public void save(Plant plant) {
		plantCollection.replaceOne(Filters.eq("id", plant.getId()),
				new Document().append("id", plant.getId()).append("name", plant.getName())
						.append("location", plant.getLocation())
						.append("wateringIntervalDays", plant.getWateringIntervalDays()).append("lastWateredDate",
								plant.getLastWateredDate().toString()),
				new ReplaceOptions().upsert(true));
	}

	@Override
	public void delete(String id) {
		plantCollection.deleteOne(Filters.eq("id", id));
	}

}