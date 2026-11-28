package com.bharat.browser.data.local

/**
 * Reference dataset of all 28 Indian States and 8 Union Territories with major districts/regions.
 */
object IndianStatesData {

    val states: Map<String, List<String>> = linkedMapOf(
        // 28 States
        "Uttar Pradesh" to listOf(
            "Lucknow", "Kanpur Nagar", "Varanasi", "Agra", "Prayagraj",
            "Meerut", "Gorakhpur", "Bareilly", "Aligarh", "Jhansi"
        ),
        "Bihar" to listOf(
            "Patna", "Gaya", "Muzaffarpur", "Bhagalpur", "Darbhanga",
            "Purnia", "Begusarai", "Rohtas", "Nalanda", "Saran"
        ),
        "Madhya Pradesh" to listOf(
            "Bhopal", "Indore", "Jabalpur", "Gwalior", "Ujjain",
            "Sagar", "Rewa", "Satna", "Dewas", "Chhindwara"
        ),
        "Rajasthan" to listOf(
            "Jaipur", "Jodhpur", "Udaipur", "Kota", "Ajmer",
            "Bikaner", "Alwar", "Bharatpur", "Sikar", "Sri Ganganagar"
        ),
        "Maharashtra" to listOf(
            "Mumbai", "Pune", "Nagpur", "Nashik", "Chhatrapati Sambhajinagar",
            "Solapur", "Kolhapur", "Amravati", "Jalgaon", "Satara"
        ),
        "Gujarat" to listOf(
            "Ahmedabad", "Surat", "Vadodara", "Rajkot", "Bhavnagar",
            "Jamnagar", "Junagadh", "Anand", "Mehsana", "Kutch"
        ),
        "Tamil Nadu" to listOf(
            "Chennai", "Coimbatore", "Madurai", "Tiruchirappalli", "Salem",
            "Tirunelveli", "Erode", "Vellore", "Thanjavur", "Thoothukudi"
        ),
        "Karnataka" to listOf(
            "Bengaluru Urban", "Mysuru", "Hubballi-Dharwad", "Mangaluru", "Belagavi",
            "Kalaburagi", "Ballari", "Shivamogga", "Tumakuru", "Vijayapura"
        ),
        "Andhra Pradesh" to listOf(
            "Visakhapatnam", "Vijayawada (NTR)", "Guntur", "Tirupati", "Kurnool",
            "Kakinada", "Nellore", "Anantapur", "Kadapa", "Prakasam"
        ),
        "Telangana" to listOf(
            "Hyderabad", "Warangal", "Nizamabad", "Karimnagar", "Khammam",
            "Nalgonda", "Mahabubnagar", "Adilabad", "Siddipet", "Rangareddy"
        ),
        "West Bengal" to listOf(
            "Kolkata", "Howrah", "Darjeeling", "Siliguri (Jalpaiguri)", "Purba Bardhaman",
            "Murshidabad", "Nadia", "Hooghly", "Paschim Medinipur", "Malda"
        ),
        "Odisha" to listOf(
            "Khordha (Bhubaneswar)", "Cuttack", "Puri", "Sambalpur", "Sundargarh",
            "Ganjam", "Balasore", "Mayurbhanj", "Koraput", "Kalahandi"
        ),
        "Punjab" to listOf(
            "Ludhiana", "Amritsar", "Jalandhar", "Patiala", "Bathinda",
            "Mohali", "Hoshiarpur", "Ferozepur", "Sangrur", "Gurdaspur"
        ),
        "Haryana" to listOf(
            "Gurugram", "Faridabad", "Karnal", "Hisar", "Panipat",
            "Ambala", "Rohtak", "Sonipat", "Kurukshetra", "Sirsa"
        ),
        "Jharkhand" to listOf(
            "Ranchi", "East Singhbhum (Jamshedpur)", "Dhanbad", "Bokaro", "Hazaribagh",
            "Deoghar", "Giridih", "Palamu", "Dumka", "Ramgarh"
        ),
        "Chhattisgarh" to listOf(
            "Raipur", "Bilaspur", "Durg", "Korba", "Raigarh",
            "Rajnandgaon", "Bastar (Jagdalpur)", "Surguja", "Dhamtari", "Mahasamund"
        ),
        "Uttarakhand" to listOf(
            "Dehradun", "Haridwar", "Nainital", "Udham Singh Nagar", "Almora",
            "Pauri Garhwal", "Tehri Garhwal", "Chamoli", "Pithoragarh"
        ),
        "Himachal Pradesh" to listOf(
            "Shimla", "Kangra", "Mandi", "Solan", "Kullu",
            "Hamirpur", "Una", "Chamba", "Sirmaur", "Bilaspur"
        ),
        "Assam" to listOf(
            "Kamrup Metropolitan (Guwahati)", "Dibrugarh", "Jorhat", "Silchar (Cachar)",
            "Nagaon", "Sonitpur", "Tinsukia", "Barpeta", "Sivasagar", "Golaghat"
        ),
        "Kerala" to listOf(
            "Thiruvananthapuram", "Ernakulam (Kochi)", "Kozhikode", "Thrissur", "Kollam",
            "Palakkad", "Alappuzha", "Kannur", "Kottayam", "Malappuram"
        ),
        "Goa" to listOf(
            "North Goa (Panaji)", "South Goa (Margao)", "Mapusa", "Vasco da Gama", "Ponda"
        ),
        "Arunachal Pradesh" to listOf(
            "Itanagar (Papum Pare)", "Tawang", "West Kameng", "East Siang",
            "Lower Subansiri", "Changlang", "Lohit", "Upper Siang"
        ),
        "Manipur" to listOf(
            "Imphal West", "Imphal East", "Thoubal", "Bishnupur",
            "Churachandpur", "Ukhrul", "Senapati", "Tamenglong"
        ),
        "Meghalaya" to listOf(
            "East Khasi Hills (Shillong)", "West Garo Hills (Tura)", "Ri-Bhoi",
            "West Jaintia Hills", "East Garo Hills", "South West Khasi Hills"
        ),
        "Mizoram" to listOf(
            "Aizawl", "Lunglei", "Champhai", "Kolasib", "Serchhip", "Lawngtlai", "Mamit"
        ),
        "Nagaland" to listOf(
            "Kohima", "Dimapur", "Mokokchung", "Tuensang", "Mon", "Wokha", "Zunheboto"
        ),
        "Sikkim" to listOf(
            "Gangtok", "Namchi", "Gyalshing", "Mangan", "Pakyong", "Soreng"
        ),
        "Tripura" to listOf(
            "West Tripura (Agartala)", "Gomati", "South Tripura", "North Tripura",
            "Dhalai", "Unakoti", "Sepahijala", "Khowai"
        ),

        // 8 Union Territories
        "Delhi" to listOf(
            "New Delhi", "Central Delhi", "North Delhi", "South Delhi",
            "East Delhi", "West Delhi", "North West Delhi", "South West Delhi"
        ),
        "Jammu and Kashmir" to listOf(
            "Srinagar", "Jammu", "Anantnag", "Baramulla", "Budgam",
            "Udhampur", "Kathua", "Pulwama", "Kupwara", "Rajouri"
        ),
        "Ladakh" to listOf(
            "Leh", "Kargil", "Nubra", "Zanskar", "Drass"
        ),
        "Chandigarh" to listOf(
            "Chandigarh Central", "Sector 17", "Manimajra", "Dhanas", "Hallomajra"
        ),
        "Puducherry" to listOf(
            "Puducherry", "Karaikal", "Mahe", "Yanam", "Oulgaret"
        ),
        "Andaman and Nicobar Islands" to listOf(
            "South Andaman (Port Blair)", "North and Middle Andaman", "Nicobar",
            "Diglipur", "Car Nicobar"
        ),
        "Dadra and Nagar Haveli and Daman and Diu" to listOf(
            "Dadra and Nagar Haveli (Silvassa)", "Daman", "Diu", "Khanvel", "Nani Daman"
        ),
        "Lakshadweep" to listOf(
            "Kavaratti", "Agatti", "Minicoy", "Amini", "Andrott"
        )
    )
}
