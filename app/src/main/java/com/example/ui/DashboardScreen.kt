package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Project
import com.example.data.RegulationArticle
import com.example.data.RegulationData

// Design Theme Palette for Professional Polish
val BbBgColor = Color(0xFFFDFBFF)
var BbTextColor = Color(0xFF1C1B1F)
val BbPrimaryPurple = Color(0xFF6750A4)
val BbDarkPurple = Color(0xFF21005D)
val BbLightPurpleContainer = Color(0xFFEADDFF)
val BbSoftPurpleCard = Color(0xFFF3EDF7)
val BbOutlinePurple = Color(0xFFD0BCFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: ProjectViewModel,
    modifier: Modifier = Modifier
) {
    val projects by viewModel.allProjects.collectAsStateWithLifecycle()
    val calculatedProject by viewModel.calculatedDraft.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0 = Calculator, 1 = My Saved Proposals, 2 = Rulebook
    var showSnippetMessage by remember { mutableStateOf<String?>(null) }

    // Synchronize sample data at start
    LaunchedEffect(Unit) {
        viewModel.initSampleProjects()
    }

    if (showSnippetMessage != null) {
        AlertDialog(
            onDismissRequest = { showSnippetMessage = null },
            confirmButton = {
                TextButton(onClick = { showSnippetMessage = null }) {
                    Text("OK", color = BbPrimaryPurple)
                }
            },
            title = { Text("Information Sync", fontWeight = FontWeight.Bold, color = BbDarkPurple) },
            text = { Text(showSnippetMessage ?: "", color = BbTextColor) },
            containerColor = BbSoftPurpleCard
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BbLightPurpleContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Menu",
                                    tint = BbDarkPurple,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    "UDCPR Planner",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = BbTextColor
                                    )
                                )
                                Text(
                                    "Professional Polish Version Guide",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = BbPrimaryPurple,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                            }
                        }
                        
                        // JD profile badge
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(BbPrimaryPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "JD",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = BbBgColor
                )
            )
        },
        containerColor = BbBgColor
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Segmented M3 bottom navigation mock at top
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BbSoftPurpleCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val tabTitles = listOf("Simulator", "My Proposals", "Rulebook")
                    val tabIcons = listOf(Icons.Default.Build, Icons.Default.List, Icons.Default.Info)

                    tabTitles.forEachIndexed { index, title ->
                        val isSelected = activeTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) BbLightPurpleContainer else Color.Transparent
                                )
                                .clickable { activeTab = index }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = tabIcons[index],
                                    contentDescription = title,
                                    tint = if (isSelected) BbDarkPurple else Color(0xFF5C6B73),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) BbDarkPurple else Color(0xFF5C6B73)
                                )
                            }
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (activeTab) {
                    0 -> CalculatorTab(
                        viewModel = viewModel,
                        currentDraft = calculatedProject,
                        onSaveClicked = {
                            viewModel.saveProject()
                            showSnippetMessage = "Your configuration [${calculatedProject.name}] has been saved successfully to 'My Saved Proposals'."
                        }
                    )
                    1 -> ProposalsTab(
                        projects = projects,
                        onDeleteProject = { viewModel.deleteProject(it) },
                        onLoadProject = {
                            viewModel.loadProjectIntoInputs(it)
                            activeTab = 0
                            showSnippetMessage = "Loaded project [${it.name}] successfully into the active Calculator workspace."
                        }
                    )
                    2 -> RulebookTab(
                        searchQuery = searchQuery,
                        onSearchChange = { viewModel.searchQuery.value = it }
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorTab(
    viewModel: ProjectViewModel,
    currentDraft: Project,
    onSaveClicked: () -> Unit
) {
    val scrollState = rememberScrollState()

    val plotAreaStr by viewModel.inputPlotArea.collectAsStateWithLifecycle()
    val roadWidthStr by viewModel.inputRoadWidth.collectAsStateWithLifecycle()
    val buildingHeightStr by viewModel.inputBuildingHeight.collectAsStateWithLifecycle()
    val numberOfUnitsStr by viewModel.inputNumberOfUnits.collectAsStateWithLifecycle()
    val unitCarpetAreaStr by viewModel.inputUnitCarpetArea.collectAsStateWithLifecycle()
    val name by viewModel.inputName.collectAsStateWithLifecycle()

    val congested by viewModel.inputIsCongested.collectAsStateWithLifecycle()
    val authClass by viewModel.inputAuthorityClass.collectAsStateWithLifecycle()
    val zone by viewModel.inputZone.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        // Title block
        Text(
            text = "Regulatory Parameter Simulator",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = BbDarkPurple,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // General Info Input Cards
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = BbSoftPurpleCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "1. Site Context Settings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = BbDarkPurple,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { viewModel.inputName.value = it },
                    label = { Text("Proposal / Project Name") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Text("Planning Authority Jurisdiction", fontSize = 11.sp, color = BbPrimaryPurple, fontWeight = FontWeight.Bold)
                
                // Dropdown mock for simplicity and premium visual
                val authorityOptions = listOf(
                    "Pune/Thane" to "Pune & Thane Corporations (Premium 15% / 35%)",
                    "MMR/Nagpur/CitySuite" to "Nagpur, Nashik, MMR Corporations (Premium 10% / 35%)",
                    "Other MCs" to "All other Municipal Corporations (Premium 10%)",
                    "Councils/RP" to "Municipal Councils, Nagar Panchayats, Regional Plans"
                )
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    authorityOptions.forEach { (key, label) ->
                            val selected = authClass == key
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) BbLightPurpleContainer else Color.Transparent)
                                    .clickable { viewModel.inputAuthorityClass.value = key }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selected, onClick = { viewModel.inputAuthorityClass.value = key })
                                Spacer(modifier = Modifier.width(4.dp))
                                Column {
                                    Text(key, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (selected) BbDarkPurple else Color.Black)
                                    Text(label, fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Is Congested Area / Core city?", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BbDarkPurple)
                        Text("Gaothan limits where relaxed setbacks and increased basic FSIs are utilized.", fontSize = 10.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = congested,
                        onCheckedChange = { viewModel.inputIsCongested.value = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BbPrimaryPurple
                        )
                    )
                }
            }
        }

        // Plot Dimensions Inputs
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = BbSoftPurpleCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "2. Plot Coordinates & Typology",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = BbDarkPurple,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = plotAreaStr,
                        onValueChange = { viewModel.inputPlotArea.value = it },
                        label = { Text("Plot Area (sq.m.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = roadWidthStr,
                        onValueChange = { viewModel.inputRoadWidth.value = it },
                        label = { Text("Road Width (m.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = buildingHeightStr,
                        onValueChange = { viewModel.inputBuildingHeight.value = it },
                        label = { Text("Proposed Height (m.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

                    val zones = listOf("Residential R-1", "Residential R-2 with Commercial", "Commercial", "Industrial")
                    var expandedZone by remember { mutableStateOf(false) }

                    Box(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                        Button(
                            onClick = { expandedZone = true },
                            colors = ButtonDefaults.buttonColors(containerColor = BbOutlinePurple),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(zone, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp, color = BbDarkPurple, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(expanded = expandedZone, onDismissRequest = { expandedZone = false }) {
                            zones.forEach { term ->
                                DropdownMenuItem(
                                    text = { Text(term) },
                                    onClick = {
                                        viewModel.inputZone.value = term
                                        expandedZone = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Occupancy & Parking Metrics Inputs
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = BbSoftPurpleCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "3. Built parameters (Parking calculation)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = BbDarkPurple,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = numberOfUnitsStr,
                        onValueChange = { viewModel.inputNumberOfUnits.value = it },
                        label = { Text("No. of Units") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = unitCarpetAreaStr,
                        onValueChange = { viewModel.inputUnitCarpetArea.value = it },
                        label = { Text("Av. Carpet Area (sq.m.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }
            }
        }

        // Live Calculation Summary Panel (Beautiful premium container modeled on the HTML doc card)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            colors = CardDefaults.cardColors(containerColor = BbLightPurpleContainer),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "UDCPR LIVE COMPLIANCE REPORT",
                        color = BbDarkPurple,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )

                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "Calculated successfully",
                        tint = BbPrimaryPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // FSI Metrics
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Basic FSI", color = BbDarkPurple.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(String.format("%.2f", currentDraft.basicFsi), color = BbDarkPurple, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Premium FSI", color = BbDarkPurple.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(String.format("Option: %.2f", currentDraft.premiumFsi), color = BbDarkPurple, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Total Max FSI", color = BbDarkPurple, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        Text(String.format("%.2f", currentDraft.maxFsi), color = BbPrimaryPurple, fontWeight = FontWeight.Black, fontSize = 22.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar mock from the design summary card!
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1.5f)) {
                        Text("Max Built-up Limit (BUA)", color = BbDarkPurple.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(String.format("%,.1f sq.m.", currentDraft.builtUpLimit), color = BbDarkPurple, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TDR Potential", color = BbDarkPurple.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(String.format("%.2f Max", currentDraft.tdrLoading), color = BbDarkPurple, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Progress indicator bar (Tailwind-like)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.4f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(BbPrimaryPurple)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Standard FSI allowance based on the authority limits", fontSize = 10.sp, color = BbDarkPurple.copy(alpha = 0.6f))

                Divider(color = BbDarkPurple.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 12.dp))

                // Setbacks Metrics
                Text("RECOMMENDED MARGINAL SETBACKS", color = BbDarkPurple, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("FRONT SETBACK", color = BbDarkPurple.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(String.format("%.2fm", currentDraft.setbackFront), color = BbDarkPurple, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SIDE SETBACK", color = BbDarkPurple.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(String.format("%.2fm", currentDraft.setbackSide), color = BbDarkPurple, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("REAR SETBACK", color = BbDarkPurple.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(String.format("%.2fm", currentDraft.setbackRear), color = BbDarkPurple, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                }

                Divider(color = BbDarkPurple.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 12.dp))

                // Open Space / Amenity Space Requirements
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Recreational Open Space (10%)", color = BbDarkPurple.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (currentDraft.openSpaceRequired) "${currentDraft.openSpaceArea} sq.m." else "N/A (<0.4Ha)",
                            color = if (currentDraft.openSpaceRequired) BbPrimaryPurple else BbDarkPurple.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Amenity Space (5%)", color = BbDarkPurple.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (currentDraft.amenitySpaceRequired) "${currentDraft.amenitySpaceArea} sq.m." else "N/A (<2.0Ha)",
                            color = if (currentDraft.amenitySpaceRequired) BbPrimaryPurple else BbDarkPurple.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                Divider(color = BbDarkPurple.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 12.dp))

                // Parking Required Panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.5f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("CAR PARKING REQUIRED", color = BbDarkPurple.copy(alpha = 0.7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${currentDraft.parkingCarsRequired} slots", color = BbPrimaryPurple, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TWO-WHEELER PARKING", color = BbDarkPurple.copy(alpha = 0.7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${currentDraft.parkingScootersRequired} slots", color = BbPrimaryPurple, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                }
            }
        }

        // Save Button Actions (Styled like the premium purple FAB/main button from HTML)
        Button(
            onClick = onSaveClicked,
            colors = ButtonDefaults.buttonColors(containerColor = BbOutlinePurple),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Save Proposal", tint = BbDarkPurple, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("SAVE PROPOSAL TO PROJECTS", color = BbDarkPurple, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ProposalsTab(
    projects: List<Project>,
    onDeleteProject: (Project) -> Unit,
    onLoadProject: (Project) -> Unit
) {
    if (projects.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "No Projects",
                    tint = BbPrimaryPurple,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "No Saved UDCPR Projects Yet",
                    fontWeight = FontWeight.Bold,
                    color = BbDarkPurple
                )
                Text(
                    "Go to the 'Simulator' tab, configure your plot, and click Save Proposal.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Your Saved UDCPR Projects (${projects.size})",
                    fontWeight = FontWeight.Bold,
                    color = BbDarkPurple,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            items(projects) { project ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BbSoftPurpleCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                project.name,
                                fontWeight = FontWeight.ExtraBold,
                                color = BbDarkPurple,
                                fontSize = 16.sp,
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(
                                onClick = { onDeleteProject(project) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color(0xFFC62828),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Authority tags / badges
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Badge(containerColor = BbLightPurpleContainer, contentColor = BbDarkPurple) {
                                Text(project.authorityClass, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                            Badge(containerColor = if (project.isCongested) Color(0xFFFFEBEE) else Color(0xFFE8F5E9), contentColor = if (project.isCongested) Color(0xFFC62828) else Color(0xFF2E7D32)) {
                                Text(
                                    if (project.isCongested) "Congested Area" else "Non-Congested Area",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                            Badge(containerColor = BbOutlinePurple, contentColor = BbDarkPurple) {
                                Text(project.zone, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Brief summary metrics grid
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Plot: ${project.plotArea}m²", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                                Text("Max FSI: ${project.maxFsi}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BbPrimaryPurple)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Premium: ${project.premiumFsi}", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                                Text("BUA: ${String.format("%,.1f", project.builtUpLimit)}m²", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BbPrimaryPurple)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Setbacks: F:${project.setbackFront}m, S:${project.setbackSide}m, R:${project.setbackRear}m",
                                fontSize = 11.sp,
                                color = BbDarkPurple,
                                fontWeight = FontWeight.Medium
                            )

                            Button(
                                onClick = { onLoadProject(project) },
                                colors = ButtonDefaults.buttonColors(containerColor = BbOutlinePurple),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Load", tint = BbDarkPurple, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit Planner", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BbDarkPurple)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RulebookTab(
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    val filteredArticles = remember(searchQuery) {
        if (searchQuery.trim().isEmpty()) {
            RegulationData.articles
        } else {
            RegulationData.articles.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true) ||
                it.contentText.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search UDCPR definitions, guidelines, page number...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = BbPrimaryPurple) },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = BbSoftPurpleCard,
                unfocusedContainerColor = BbSoftPurpleCard
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            if (filteredArticles.isEmpty()) {
                item {
                    Text(
                        "No matching guideline articles found.",
                        color = Color.Gray,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(filteredArticles) { article ->
                    var isExpanded by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isExpanded = !isExpanded },
                        colors = CardDefaults.cardColors(containerColor = BbSoftPurpleCard),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        article.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = BbDarkPurple
                                    )
                                    Text(
                                        "${article.category} • Page ${article.page}",
                                        fontSize = 10.sp,
                                        color = BbPrimaryPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Expand",
                                    tint = BbDarkPurple
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                article.description,
                                fontSize = 12.sp,
                                color = BbTextColor.copy(alpha = 0.8f)
                            )

                            AnimatedVisibility(visible = isExpanded) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    Divider(color = BbOutlinePurple.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 8.dp))
                                    Text(
                                        text = article.contentText,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = BbTextColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
