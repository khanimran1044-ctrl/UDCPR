package com.example.data

data class RegulationArticle(
    val title: String,
    val category: String,
    val description: String,
    val page: String,
    val contentText: String
)

object RegulationData {
    val articles = listOf(
        RegulationArticle(
            title = "Floor Space Index (FSI)",
            category = "Core Concepts",
            description = "The ratio of combined built-up area of all floors to the total area of the plot.",
            page = "7",
            contentText = "F.S.I. = Area covered by P line as mentioned in Regulation No.6.6 on all floors / Net Plot area.\n\nPremium FSI: Additional FSI made available on payment of premium as prescribed under these regulations.\n\nTDR (Transferable Development Rights): Development rights of land surrendered to the authority, which can be utilized on other plots or sold."
        ),
        RegulationArticle(
            title = "Carpet Area",
            category = "Definitions",
            description = "The net usable floor area of an apartment, excluding the area covered by the external walls.",
            page = "4",
            contentText = "Carpet area means the net usable floor area of an apartment, excluding the area covered by the external walls, areas under services shafts, exclusive balcony or veranda area and exclusive open terrace area, but includes the area covered by the internal partition walls of the apartment."
        ),
        RegulationArticle(
            title = "Special Building",
            category = "Definitions",
            description = "High-density or large area occupancies requiring special fire NOCs and clearances.",
            page = "11",
            contentText = "Special Building means:\ni) Any multi-storeyed building which is more than 24 m. in height measured from ground level, or\nii) Buildings for educational, assembly, mercantile, institutional, industrial, storage and hazardous occupancies having built-up area 500 Sq.m. or more on any floor irrespective of height, or\niii) Any building with mixed occupancies where built-up area is 500 sq.m. or more on any floor."
        ),
        RegulationArticle(
            title = "High-Rise Building",
            category = "Definitions",
            description = "Buildings exceeding the standard height threshold of 24 meters.",
            page = "8",
            contentText = "High-rise Building means a building having a height of 24 m. or more above the average surrounding ground level. (Excluding chimneys, cooling towers, boiler, lift machine rooms, and water tanks)."
        ),
        RegulationArticle(
            title = "Congested Area / Core Area",
            category = "Zoning",
            description = "Densely populated historic city parts where relaxed setbacks and increased FSIs are applied.",
            page = "5",
            contentText = "In case of Regional Plan area, a land included within the gaothan as determined under Maharashtra Land Revenue Code, 1966, or specifically earmarked in the Development Plan as Congested Area. (In Nashik, this is termed 'Core Area'). Plot holdings above 0.40 Hectare are treated under Non-Congested regulations except for FSI."
        ),
        RegulationArticle(
            title = "Recreational Open Space Requirements",
            category = "Open Space",
            description = "Mandatory open space to be left for public or society use in large layouts.",
            page = "48",
            contentText = "In any layout or subdivision admeasuring 0.4 ha (4000 sq.m.) or more, 10% of the area under layout shall be earmarked as recreational open space, which shall, as far as possible, be provided in one place.\n\nMinimum dimensions: No side of such open space shall be less than 10.0 m."
        ),
        RegulationArticle(
            title = "Amenity Space",
            category = "Open Space",
            description = "Mandatory land to be surrendered or developed for public amenities in giant development plots.",
            page = "51",
            contentText = "In areas of Local Authorities, Amenity Space must be provided as follows:\n- Plot area < 20,000 sq.m. (2.0 ha): NIL\n- Plot area >= 20,000 sq.m.: 5% of the total area must be kept as Amenity Space.\n\nAmenities include gardens, playgrounds, municipal schools, hospitals, fire brigades, and housing for project affected persons."
        ),
        RegulationArticle(
            title = "Balcony Restrictions",
            category = "Building Parts",
            description = "Projections for sitting out, subject to size and depth limits.",
            page = "159",
            contentText = "Balcony or balconies of a minimum width of 1.0 m. and maximum of 2.0 m. may be permitted in residential and other buildings at any floor except ground floor.\n\nIn Non-Congested Area: No balcony shall reduce the marginal open space to less than 2.0 m. up to 24.0 m. building height. For height > 24.0 m., no balcony shall reduce margin to less than 6.0 m. on 1st floor."
        ),
        RegulationArticle(
            title = "Plinth Margin & Height",
            category = "Building Parts",
            description = "Drainage and safety height margins for building bases.",
            page = "153",
            contentText = "i) The height of the plinth shall not be less than 30 cm above the surrounding ground level, ensuring adequate site drainage.\nii) In flood-prone areas, the plinth must be at least 45 cm above the high flood level.\niii) Covered parking spaces and garages must be raised at least 15 cm above surrounding ground."
        ),
        RegulationArticle(
            title = "Tenement / Dwelling Unit",
            category = "Definitions",
            description = "An independent residential unit containing cooking, living, and sanitary facilities.",
            page = "6",
            contentText = "An independent housing unit with separate facilities for living, cooking, and sanitary requirements. In inclusive housing schemes, affordable tenements range in size between 30.0 and 50.0 sq.m. carpet area."
        )
    )
}
