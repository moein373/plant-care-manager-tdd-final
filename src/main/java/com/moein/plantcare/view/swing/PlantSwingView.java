package com.moein.plantcare.view.swing;

import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JFrame;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.view.PlantView;

public class PlantSwingView extends JFrame implements PlantView {

	private static final long serialVersionUID = 1L;

	private DefaultListModel<Plant> listPlantsModel;
	private PlantController plantController;

	public PlantSwingView() {
		setTitle("Plant View");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		listPlantsModel = new DefaultListModel<>();
	}

	public void setPlantController(PlantController plantController) {
		this.plantController = plantController;
	}

	DefaultListModel<Plant> getListPlantsModel() {
		return listPlantsModel;
	}

	@Override
	public void showAllPlants(List<Plant> plants) {
	}

	@Override
	public void showError(String message, Plant plant) {
	}

	@Override
	public void plantAdded(Plant plant) {
	}

	@Override
	public void plantRemoved(Plant plant) {
	}

	@Override
	public void plantUpdated(Plant plant) {
	}

}