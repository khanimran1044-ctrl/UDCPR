package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Project
import com.example.data.ProjectRepository
import com.example.utils.UdcoprEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProjectViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProjectRepository
    val allProjects: StateFlow<List<Project>>

    // Draft/Input states for the simulator/calculator
    val inputName = MutableStateFlow("New Proposal")
    val inputAuthorityClass = MutableStateFlow("Pune/Thane")
    val inputIsCongested = MutableStateFlow(false)
    val inputPlotArea = MutableStateFlow("500.0")
    val inputRoadWidth = MutableStateFlow("12.0")
    val inputZone = MutableStateFlow("Residential R-1")
    val inputBuildingHeight = MutableStateFlow("15.0")
    val inputNumberOfUnits = MutableStateFlow("10")
    val inputUnitCarpetArea = MutableStateFlow("85.0")

    // State for search query in rules guide
    val searchQuery = MutableStateFlow("")

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ProjectRepository(database.projectDao())
        allProjects = repository.allProjects
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    // Dynamic calculated states based on current inputs
    @Suppress("UNCHECKED_CAST")
    val calculatedDraft: StateFlow<Project> = combine<Any, Project>(
        listOf<Flow<Any>>(
            inputName, inputAuthorityClass, inputIsCongested, inputPlotArea, inputRoadWidth,
            inputZone, inputBuildingHeight, inputNumberOfUnits, inputUnitCarpetArea
        )
    ) { array ->
        val name = array[0] as String
        val auth = array[1] as String
        val congested = array[2] as Boolean
        val plotStr = array[3] as String
        val roadStr = array[4] as String
        val zone = array[5] as String
        val heightStr = array[6] as String
        val unitsStr = array[7] as String
        val carpetStr = array[8] as String
        
        val plot = plotStr.toDoubleOrNull() ?: 0.0
        val road = roadStr.toDoubleOrNull() ?: 0.0
        val height = heightStr.toDoubleOrNull() ?: 0.0
        val units = unitsStr.toIntOrNull() ?: 0
        val carpet = carpetStr.toDoubleOrNull() ?: 0.0

        // Run calculations
        val fsi = UdcoprEngine.calculateFsi(auth, congested, road)
        val setbacks = UdcoprEngine.calculateSetbacks(congested, road, plot, height)
        val parking = UdcoprEngine.calculateParking(units, carpet, zone)
        val spaces = UdcoprEngine.calculateOpenSpaces(plot)

        Project(
            name = name,
            authorityClass = auth,
            isCongested = congested,
            plotArea = plot,
            roadWidth = road,
            zone = zone,
            buildingHeight = height,
            numberOfUnits = units,
            unitCarpetArea = carpet,
            basicFsi = fsi.basic,
            premiumFsi = fsi.premium,
            tdrLoading = fsi.tdr,
            maxFsi = fsi.total,
            builtUpLimit = plot * fsi.total,
            setbackFront = setbacks.front,
            setbackSide = setbacks.side,
            setbackRear = setbacks.rear,
            parkingCarsRequired = parking.cars,
            parkingScootersRequired = parking.scooters,
            openSpaceRequired = spaces.recreationalRequired,
            openSpaceArea = spaces.recreationalArea,
            amenitySpaceRequired = spaces.amenityRequired,
            amenitySpaceArea = spaces.amenityArea
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Project(
            name = "", authorityClass = "Pune/Thane", isCongested = false, plotArea = 0.0,
            roadWidth = 0.0, zone = "Residential R-1", buildingHeight = 0.0, numberOfUnits = 0,
            unitCarpetArea = 0.0, basicFsi = 0.0, premiumFsi = 0.0, tdrLoading = 0.0, maxFsi = 0.0,
            builtUpLimit = 0.0, setbackFront = 0.0, setbackSide = 0.0, setbackRear = 0.0,
            parkingCarsRequired = 0, parkingScootersRequired = 0, openSpaceRequired = false, openSpaceArea = 0.0,
            amenitySpaceRequired = false, amenitySpaceArea = 0.0
        )
    )

    fun loadProjectIntoInputs(project: Project) {
        inputName.value = project.name
        inputAuthorityClass.value = project.authorityClass
        inputIsCongested.value = project.isCongested
        inputPlotArea.value = project.plotArea.toString()
        inputRoadWidth.value = project.roadWidth.toString()
        inputZone.value = project.zone
        inputBuildingHeight.value = project.buildingHeight.toString()
        inputNumberOfUnits.value = project.numberOfUnits.toString()
        inputUnitCarpetArea.value = project.unitCarpetArea.toString()
    }

    fun saveProject() {
        viewModelScope.launch {
            val project = calculatedDraft.value
            repository.insert(project)
        }
    }

    fun deleteProject(project: Project) {
        viewModelScope.launch {
            repository.delete(project)
        }
    }

    fun initSampleProjects() {
        viewModelScope.launch {
            // Check if db is empty before adding samples
            if (allProjects.value.isEmpty()) {
                val sample1 = Project(
                    name = "Proposed Apartment Pune",
                    authorityClass = "Pune/Thane",
                    isCongested = false,
                    plotArea = 1200.0,
                    roadWidth = 15.0,
                    zone = "Residential R-1",
                    buildingHeight = 21.0,
                    numberOfUnits = 24,
                    unitCarpetArea = 75.0,
                    basicFsi = 1.10,
                    premiumFsi = 0.50,
                    tdrLoading = 0.90,
                    maxFsi = 2.50,
                    builtUpLimit = 3000.0,
                    setbackFront = 3.00,
                    setbackSide = 3.20,
                    setbackRear = 3.20,
                    parkingCarsRequired = 12,
                    parkingScootersRequired = 24,
                    openSpaceRequired = false,
                    openSpaceArea = 0.0,
                    amenitySpaceRequired = false,
                    amenitySpaceArea = 0.0
                )

                val sample2 = Project(
                    name = "Thane Commercial Complex",
                    authorityClass = "Pune/Thane",
                    isCongested = true,
                    plotArea = 4500.0,
                    roadWidth = 24.0,
                    zone = "Commercial",
                    buildingHeight = 35.0,
                    numberOfUnits = 40,
                    unitCarpetArea = 120.0,
                    basicFsi = 2.00,
                    premiumFsi = 0.30,
                    tdrLoading = 0.50,
                    maxFsi = 2.80,
                    builtUpLimit = 12600.0,
                    setbackFront = 2.00,
                    setbackSide = 2.00,
                    setbackRear = 2.00,
                    parkingCarsRequired = 12,
                    parkingScootersRequired = 48,
                    openSpaceRequired = true,
                    openSpaceArea = 450.0,
                    amenitySpaceRequired = false,
                    amenitySpaceArea = 0.0
                )

                repository.insert(sample1)
                repository.insert(sample2)
            }
        }
    }
}
