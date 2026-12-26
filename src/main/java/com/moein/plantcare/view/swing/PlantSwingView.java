package com.moein.plantcare.view.swing;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.view.PlantView;

public class PlantSwingView extends JFrame implements PlantView {

	private static final long serialVersionUID = 1L;

	private JTextField txtId;
	private JTextField txtName;
	private JTextField txtLocation;
	private JTextField txtWateringInterval;
	private JTextField txtLastWateredDate;
	private JButton btnAdd;
	private JButton btnDelete;
	private JButton btnWater;
	private JLabel lblError;
	private JList<Plant> listPlants;
	private DefaultListModel<Plant> listPlantsModel;
	private PlantController plantController;

	public PlantSwingView() {
		setTitle("Plant View");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 400);

		JPanel contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(0, 2, 5, 5));
		contentPane.add(panel, BorderLayout.NORTH);

		JLabel lblId = new JLabel("id");
		panel.add(lblId);

		txtId = new JTextField();
		txtId.setName("idTextBox");
		panel.add(txtId);
		txtId.setColumns(10);

		JLabel lblName = new JLabel("name");
		panel.add(lblName);

		txtName = new JTextField();
		txtName.setName("nameTextBox");
		panel.add(txtName);
		txtName.setColumns(10);

		JLabel lblLocation = new JLabel("location");
		panel.add(lblLocation);

		txtLocation = new JTextField();
		txtLocation.setName("locationTextBox");
		panel.add(txtLocation);
		txtLocation.setColumns(10);

		JLabel lblWateringInterval = new JLabel("watering interval");
		panel.add(lblWateringInterval);

		txtWateringInterval = new JTextField();
		txtWateringInterval.setName("wateringIntervalTextBox");
		panel.add(txtWateringInterval);
		txtWateringInterval.setColumns(10);

		JLabel lblLastWateredDate = new JLabel("last watered date");
		panel.add(lblLastWateredDate);

		txtLastWateredDate = new JTextField();
		txtLastWateredDate.setName("lastWateredDateTextBox");
		panel.add(txtLastWateredDate);
		txtLastWateredDate.setColumns(10);

		btnAdd = new JButton("Add");
		btnAdd.setEnabled(false);
		panel.add(btnAdd);

		KeyAdapter btnAddEnabler = new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				btnAdd.setEnabled(!txtId.getText().trim().isEmpty() && !txtName.getText().trim().isEmpty()
						&& !txtLocation.getText().trim().isEmpty() && isWateringIntervalValid()
						&& isLastWateredDateValid());
			}
		};
		txtId.addKeyListener(btnAddEnabler);
		txtName.addKeyListener(btnAddEnabler);
		txtLocation.addKeyListener(btnAddEnabler);
		txtWateringInterval.addKeyListener(btnAddEnabler);
		txtLastWateredDate.addKeyListener(btnAddEnabler);

		JScrollPane scrollPane = new JScrollPane();
		contentPane.add(scrollPane, BorderLayout.CENTER);

		listPlantsModel = new DefaultListModel<>();
		listPlants = new JList<>(listPlantsModel);
		listPlants.setName("plantList");
		listPlants.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		scrollPane.setViewportView(listPlants);

		JPanel panelButtons = new JPanel();
		contentPane.add(panelButtons, BorderLayout.SOUTH);

		btnDelete = new JButton("Delete Selected");
		btnDelete.setEnabled(false);
		panelButtons.add(btnDelete);

		btnWater = new JButton("Water Selected");
		btnWater.setEnabled(false);
		panelButtons.add(btnWater);

		lblError = new JLabel(" ");
		lblError.setName("errorMessageLabel");
		panelButtons.add(lblError);

		listPlants.addListSelectionListener(e -> {
			boolean plantSelected = listPlants.getSelectedIndex() != -1;
			btnDelete.setEnabled(plantSelected);
			btnWater.setEnabled(plantSelected);
		});

		btnAdd.addActionListener(e -> new Thread(
				() -> plantController.newPlant(new Plant(txtId.getText().trim(), txtName.getText().trim(),
						txtLocation.getText().trim(), Integer.parseInt(txtWateringInterval.getText().trim()),
						LocalDate.parse(txtLastWateredDate.getText().trim()))))
				.start());

		btnDelete.addActionListener(
				e -> new Thread(() -> plantController.deletePlant(listPlants.getSelectedValue())).start());

		btnWater.addActionListener(
				e -> new Thread(() -> plantController.waterPlant(listPlants.getSelectedValue())).start());
	}

	private boolean isWateringIntervalValid() {
		try {
			Integer.parseInt(txtWateringInterval.getText().trim());
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	private boolean isLastWateredDateValid() {
		try {
			LocalDate.parse(txtLastWateredDate.getText().trim());
			return true;
		} catch (DateTimeParseException e) {
			return false;
		}
	}

	public void setPlantController(PlantController plantController) {
		this.plantController = plantController;
	}

	DefaultListModel<Plant> getListPlantsModel() {
		return listPlantsModel;
	}

	@Override
	public void showAllPlants(List<Plant> plants) {
		SwingUtilities.invokeLater(() -> {
			listPlantsModel.clear();
			plants.forEach(listPlantsModel::addElement);
			resetErrorLabel();
		});
	}

	@Override
	public void showError(String message, Plant plant) {
		SwingUtilities.invokeLater(() -> lblError.setText(message + ": " + plant));
	}

	@Override
	public void plantAdded(Plant plant) {
		SwingUtilities.invokeLater(() -> {
			listPlantsModel.addElement(plant);
			resetErrorLabel();
		});
	}

	@Override
	public void plantRemoved(Plant plant) {
		SwingUtilities.invokeLater(() -> {
			listPlantsModel.removeElement(plant);
			resetErrorLabel();
		});
	}

	private void resetErrorLabel() {
		lblError.setText(" ");
	}

}