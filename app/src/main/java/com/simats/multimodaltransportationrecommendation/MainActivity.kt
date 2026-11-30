package com.simats.multimodaltransportationrecommendation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.multimodaltransportationrecommendation.data.model.places.TouristPlace
import com.simats.multimodaltransportationrecommendation.data.model.routes.RouteOption
import com.simats.multimodaltransportationrecommendation.data.model.trips.BookedJourneyData
import com.simats.multimodaltransportationrecommendation.data.model.trips.TripItem
import com.simats.multimodaltransportationrecommendation.ui.booking.ReviewBookingScreen
import com.simats.multimodaltransportationrecommendation.ui.booking.ReviewBookingViewModel
import com.simats.multimodaltransportationrecommendation.ui.compare.CompareRoutesScreen
import com.simats.multimodaltransportationrecommendation.ui.compare.CompareRoutesViewModel
import com.simats.multimodaltransportationrecommendation.ui.destination.DestinationScreen
import com.simats.multimodaltransportationrecommendation.ui.home.HomeScreen
import com.simats.multimodaltransportationrecommendation.ui.journey.OnYourWayScreen
import com.simats.multimodaltransportationrecommendation.ui.onboarding.OnboardingScreen
import com.simats.multimodaltransportationrecommendation.ui.options.TripOptionsScreen
import com.simats.multimodaltransportationrecommendation.ui.places.TouristPlaceDetailScreen
import com.simats.multimodaltransportationrecommendation.ui.preferences.TravelPreferencesScreen
import com.simats.multimodaltransportationrecommendation.ui.profile.ProfileScreen
import com.simats.multimodaltransportationrecommendation.ui.recommended.RecommendedRouteScreen
import com.simats.multimodaltransportationrecommendation.ui.reroute.SmarterWayScreen
import com.simats.multimodaltransportationrecommendation.ui.routes.RouteResultsScreen
import com.simats.multimodaltransportationrecommendation.ui.saved.SavedScreen
import com.simats.multimodaltransportationrecommendation.ui.signin.SignInScreen
import com.simats.multimodaltransportationrecommendation.ui.signup.CreateAccountScreen
import com.simats.multimodaltransportationrecommendation.ui.splash.SplashScreen
import com.simats.multimodaltransportationrecommendation.ui.theme.MultiModalTransportationRecommendationTheme
import com.simats.multimodaltransportationrecommendation.ui.ticket.YourTicketScreen
import com.simats.multimodaltransportationrecommendation.ui.transitservice.TransitServiceScreen
import com.simats.multimodaltransportationrecommendation.ui.trips.MyTripsScreen
import com.simats.multimodaltransportationrecommendation.ui.trips.TripDetailScreen
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize shared high-performance image cache to eliminate image loading lag
        val imageLoader = ImageLoader.Builder(applicationContext)
            .memoryCache {
                MemoryCache.Builder(applicationContext)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(applicationContext.cacheDir.resolve("image_cache"))
                    .maxSizeBytes(60L * 1024 * 1024)
                    .build()
            }
            .respectCacheHeaders(false)
            .build()
        Coil.setImageLoader(imageLoader)

        enableEdgeToEdge()
        setContent {
            MultiModalTransportationRecommendationTheme {
                // Navigation Backstack History & Animated Transitions
                var screenBackStack by rememberSaveable { mutableStateOf(listOf("splash")) }
                var isNavigatingBack by remember { mutableStateOf(false) }
                var preferencesReturnScreen by rememberSaveable { mutableStateOf("home") }

                val currentScreen = screenBackStack.lastOrNull() ?: "home"

                fun navigateTo(screen: String, clearTop: Boolean = false) {
                    isNavigatingBack = false
                    screenBackStack = if (clearTop) {
                        listOf(screen)
                    } else {
                        if (screenBackStack.lastOrNull() == screen) screenBackStack else screenBackStack + screen
                    }
                }

                fun navigateBack(): Boolean {
                    if (currentScreen == "home") {
                        isNavigatingBack = true
                        if (screenBackStack.size > 1 && screenBackStack.dropLast(1).lastOrNull() == "preferences") {
                            screenBackStack = screenBackStack.dropLast(1)
                        } else {
                            screenBackStack = listOf("onboarding", "signin", "signup", "preferences")
                        }
                        return true
                    }
                    if (currentScreen == "preferences") {
                        isNavigatingBack = true
                        if (preferencesReturnScreen == "profile" && screenBackStack.contains("profile")) {
                            val idx = screenBackStack.indexOf("profile")
                            screenBackStack = screenBackStack.take(idx + 1)
                        } else if (screenBackStack.size > 1 && screenBackStack.dropLast(1).lastOrNull() == "signup") {
                            screenBackStack = screenBackStack.dropLast(1)
                        } else {
                            screenBackStack = listOf("onboarding", "signin", "signup")
                        }
                        return true
                    }
                    if (currentScreen == "signup") {
                        isNavigatingBack = true
                        if (screenBackStack.size > 1 && screenBackStack.dropLast(1).lastOrNull() == "signin") {
                            screenBackStack = screenBackStack.dropLast(1)
                        } else {
                            screenBackStack = listOf("onboarding", "signin")
                        }
                        return true
                    }
                    if (currentScreen == "signin") {
                        isNavigatingBack = true
                        if (screenBackStack.size > 1 && screenBackStack.dropLast(1).lastOrNull() == "onboarding") {
                            screenBackStack = screenBackStack.dropLast(1)
                        } else {
                            screenBackStack = listOf("onboarding")
                        }
                        return true
                    }
                    if (screenBackStack.size > 1) {
                        isNavigatingBack = true
                        screenBackStack = screenBackStack.dropLast(1)
                        return true
                    }
                    return false
                }

                fun navigateTab(tabScreen: String) {
                    if (screenBackStack.lastOrNull() != tabScreen) {
                        isNavigatingBack = (tabScreen == "home")
                        if (tabScreen == "home") {
                            screenBackStack = if (screenBackStack.contains("preferences")) listOf("preferences", "home") else listOf("home")
                        } else {
                            if (screenBackStack.contains(tabScreen)) {
                                val idx = screenBackStack.indexOf(tabScreen)
                                screenBackStack = screenBackStack.take(idx + 1)
                            } else {
                                screenBackStack = listOf("home", tabScreen)
                            }
                        }
                    }
                }

                // Android System Back Navigation (Back button & Predictive edge-swipe back)
                BackHandler(enabled = screenBackStack.size > 1 || currentScreen in listOf("home", "preferences", "signup", "signin")) {
                    navigateBack()
                }

                var searchOrigin by rememberSaveable { mutableStateOf("Chennai Central") }
                var searchDestination by rememberSaveable { mutableStateOf("Marina Beach & Promenade") }
                var searchDateTime by rememberSaveable { mutableStateOf(com.simats.multimodaltransportationrecommendation.ui.home.HomeViewModel.getCurrentDynamicTime()) }
                var activeGroupId by rememberSaveable { mutableStateOf(1) }

                var selectedTouristPlace by androidx.compose.runtime.remember { mutableStateOf<TouristPlace?>(null) }
                var selectedRouteOption by androidx.compose.runtime.remember { mutableStateOf<RouteOption?>(null) }
                var activeTicketBooking by androidx.compose.runtime.remember { mutableStateOf<BookedJourneyData?>(null) }
                var activeTicketTrip by androidx.compose.runtime.remember { mutableStateOf<TripItem?>(null) }
                var selectedFacilityCategory by androidx.compose.runtime.remember { mutableStateOf<String?>(null) }
                var selectedFacilityCity by androidx.compose.runtime.remember { mutableStateOf<String?>(null) }

                val density = LocalDensity.current
                var dragStartX by remember { mutableFloatStateOf(0f) }
                var totalDragDistanceX by remember { mutableFloatStateOf(0f) }

                // Universal Horizontal Swipe-Back Gesture Modifier for all screens
                val swipeBackModifier = if (screenBackStack.size > 1 || currentScreen in listOf("home", "preferences", "signup", "signin")) {
                    Modifier.pointerInput(currentScreen, screenBackStack.size) {
                        val edgeZonePx = with(density) { 140.dp.toPx() }
                        val swipeThresholdPx = with(density) { 45.dp.toPx() }

                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                dragStartX = offset.x
                                totalDragDistanceX = 0f
                            },
                            onDragEnd = {
                                if (dragStartX <= edgeZonePx && totalDragDistanceX >= swipeThresholdPx) {
                                    navigateBack()
                                }
                                dragStartX = 0f
                                totalDragDistanceX = 0f
                            },
                            onDragCancel = {
                                dragStartX = 0f
                                totalDragDistanceX = 0f
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                if (dragStartX <= edgeZonePx) {
                                    if (dragAmount > 0) {
                                        totalDragDistanceX += dragAmount
                                        if (totalDragDistanceX >= swipeThresholdPx) {
                                            change.consume()
                                        }
                                    }
                                }
                            }
                        )
                    }
                } else {
                    Modifier
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(swipeBackModifier)
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            if (isNavigatingBack) {
                                (slideInHorizontally(
                                    initialOffsetX = { fullWidth -> -fullWidth / 3 },
                                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                                ) + fadeIn(animationSpec = tween(280))).togetherWith(
                                    slideOutHorizontally(
                                        targetOffsetX = { fullWidth -> fullWidth },
                                        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                                    ) + fadeOut(animationSpec = tween(180))
                                )
                            } else {
                                (slideInHorizontally(
                                    initialOffsetX = { fullWidth -> fullWidth },
                                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                                ) + fadeIn(animationSpec = tween(300))).togetherWith(
                                    slideOutHorizontally(
                                        targetOffsetX = { fullWidth -> -fullWidth / 3 },
                                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                                    ) + fadeOut(animationSpec = tween(180))
                                )
                            }
                        },
                        label = "ScreenTransition"
                    ) { targetScreen ->
                        when (targetScreen) {
                            "splash" -> SplashScreen(
                                onGetStarted = {
                                    navigateTo("onboarding", clearTop = true)
                                }
                            )
                            "onboarding" -> OnboardingScreen(
                                onGetStarted = {
                                    navigateTo("signin")
                                },
                                onSignIn = {
                                    navigateTo("signin")
                                }
                            )
                            "signin" -> SignInScreen(
                                onBack = {
                                    navigateBack()
                                },
                                onSignInSuccess = {
                                    screenBackStack = listOf("onboarding", "signin", "signup", "preferences", "home")
                                },
                                onCreateAccount = {
                                    navigateTo("signup")
                                }
                            )
                            "signup" -> CreateAccountScreen(
                                onBack = {
                                    navigateBack()
                                },
                                onAccountCreated = {
                                    preferencesReturnScreen = "home"
                                    navigateTo("preferences")
                                },
                                onSignInClicked = {
                                    navigateBack()
                                }
                            )
                            "preferences" -> TravelPreferencesScreen(
                                onBack = {
                                    navigateBack()
                                },
                                onSavePreferences = {
                                    if (preferencesReturnScreen == "home") {
                                        navigateTo("home")
                                    } else {
                                        navigateBack()
                                    }
                                }
                            )
                            "home" -> HomeScreen(
                                onPlanJourney = { origin, dest, dateTime ->
                                    searchOrigin = origin
                                    searchDestination = dest
                                    searchDateTime = dateTime
                                    navigateTo("routeresults")
                                },
                                onOpenPlaceDetail = { place ->
                                    selectedTouristPlace = place
                                    navigateTo("placedetail")
                                },
                                onOpenGroupTravel = {
                                    navigateTo("grouptravel")
                                },
                                onOpenAiTravelAdvisor = {
                                    navigateTo("aitraveladvisor")
                                },
                                onNavigateTab = { tab ->
                                    when (tab) {
                                        "Explore" -> navigateTab("home")
                                        "My trips" -> navigateTab("mytrips")
                                        "Saved" -> navigateTab("saved")
                                        "Profile" -> navigateTab("profile")
                                    }
                                }
                            )
                            "grouptravel" -> {
                                val groupVm: com.simats.multimodaltransportationrecommendation.ui.grouptravel.GroupTravelViewModel = viewModel()
                                com.simats.multimodaltransportationrecommendation.ui.grouptravel.GroupTravelDashboardScreen(
                                    viewModel = groupVm,
                                    onBack = { navigateBack() },
                                    onCreateGroup = { navigateTo("creategroup") },
                                    onJoinGroup = { navigateTo("joingroup") },
                                    onOpenGroupDetails = { gId ->
                                        activeGroupId = gId
                                        navigateTo("groupdetails")
                                    }
                                )
                            }
                            "creategroup" -> {
                                val groupVm: com.simats.multimodaltransportationrecommendation.ui.grouptravel.GroupTravelViewModel = viewModel()
                                com.simats.multimodaltransportationrecommendation.ui.grouptravel.CreateGroupScreen(
                                    viewModel = groupVm,
                                    onBack = { navigateBack() },
                                    onGroupCreated = { group ->
                                        activeGroupId = group.groupId
                                        navigateTo("groupdetails")
                                    }
                                )
                            }
                            "joingroup" -> {
                                val groupVm: com.simats.multimodaltransportationrecommendation.ui.grouptravel.GroupTravelViewModel = viewModel()
                                com.simats.multimodaltransportationrecommendation.ui.grouptravel.JoinGroupScreen(
                                    viewModel = groupVm,
                                    onBack = { navigateBack() },
                                    onJoinedSuccess = {
                                        navigateBack()
                                    }
                                )
                            }
                            "groupdetails" -> {
                                val groupVm: com.simats.multimodaltransportationrecommendation.ui.grouptravel.GroupTravelViewModel = viewModel()
                                com.simats.multimodaltransportationrecommendation.ui.grouptravel.GroupDetailsScreen(
                                    viewModel = groupVm,
                                    groupId = activeGroupId,
                                    onBack = { navigateBack() },
                                    onViewTransitRoute = { origin, dest ->
                                        searchOrigin = origin
                                        searchDestination = dest
                                        navigateTo("routeresults")
                                    }
                                )
                            }
                            "groupmembers" -> {
                                val groupVm: com.simats.multimodaltransportationrecommendation.ui.grouptravel.GroupTravelViewModel = viewModel()
                                com.simats.multimodaltransportationrecommendation.ui.grouptravel.GroupMembersScreen(
                                    viewModel = groupVm,
                                    groupId = activeGroupId,
                                    onBack = { navigateBack() }
                                )
                            }
                            "grouplocationsettings" -> {
                                val groupVm: com.simats.multimodaltransportationrecommendation.ui.grouptravel.GroupTravelViewModel = viewModel()
                                com.simats.multimodaltransportationrecommendation.ui.grouptravel.GroupLocationSettingsScreen(
                                    viewModel = groupVm,
                                    groupId = activeGroupId,
                                    onBack = { navigateBack() }
                                )
                            }
                            "placedetail" -> TouristPlaceDetailScreen(
                                initialPlace = selectedTouristPlace,
                                onBack = {
                                    navigateBack()
                                },
                                onPlanJourneyToPlace = { destinationName ->
                                    searchOrigin = "Chennai Central"
                                    searchDestination = destinationName
                                    navigateTo("routeresults")
                                }
                            )
                            "aitraveladvisor" -> com.simats.multimodaltransportationrecommendation.ui.aitravel.AiTravelAdvisorScreen(
                                initialOrigin = searchOrigin,
                                initialDestination = searchDestination,
                                onBack = { navigateBack() },
                                onOpenPlaceDetail = { place ->
                                    selectedTouristPlace = place
                                    navigateTo("placedetail")
                                },
                                onViewMyTrips = { navigateTo("mytrips") },
                                onOpenNearbyFacilities = { origin, dest, targetCity, category ->
                                    searchOrigin = origin
                                    searchDestination = dest
                                    selectedFacilityCity = targetCity ?: dest
                                    selectedFacilityCategory = category
                                    navigateTo("nearbyfacilities")
                                }
                            )
                            "nearbyfacilities" -> com.simats.multimodaltransportationrecommendation.ui.facilities.NearbyFacilitiesScreen(
                                origin = searchOrigin,
                                destination = searchDestination,
                                initialCity = selectedFacilityCity ?: searchDestination,
                                initialCategory = selectedFacilityCategory,
                                onBack = { navigateBack() },
                                onOpenStopover = { navigateTo("aismartstopover") }
                            )
                            "aismartstopover" -> com.simats.multimodaltransportationrecommendation.ui.stopover.AiSmartStopoverScreen(
                                origin = searchOrigin,
                                destination = searchDestination,
                                onBack = { navigateBack() },
                                onViewRouteMap = { navigateTo("routeresults") },
                                onStartJourney = { navigateTo("onyourway") }
                            )
                            "destination" -> DestinationScreen(
                                initialOrigin = searchOrigin,
                                initialDestination = searchDestination,
                                onBack = {
                                    navigateBack()
                                },
                                onSearchRoutes = { origin, dest ->
                                    searchOrigin = origin
                                    searchDestination = dest
                                    navigateTo("routeresults")
                                }
                            )
                            "tripoptions" -> TripOptionsScreen(
                                onBack = {
                                    navigateBack()
                                },
                                onShowRoutes = {
                                    navigateTo("routeresults")
                                }
                            )
                            "routeresults" -> RouteResultsScreen(
                                origin = searchOrigin,
                                destination = searchDestination,
                                dateTime = searchDateTime,
                                onBack = {
                                    navigateBack()
                                },
                                onStartJourney = { route ->
                                    selectedRouteOption = route
                                    navigateTo("reviewbooking")
                                },
                                onCompareRoutes = { route, _ ->
                                    selectedRouteOption = route
                                    navigateTo("compareroutes")
                                },
                                onOpenPlaceDetail = { place ->
                                    selectedTouristPlace = place
                                    navigateTo("placedetail")
                                },
                                onPlanMultiDay = {
                                    navigateTo("aitraveladvisor")
                                },
                                onOpenNearbyFacilities = {
                                    selectedFacilityCategory = null
                                    navigateTo("nearbyfacilities")
                                }
                            )
                            "compareroutes" -> {
                                val compareVm: CompareRoutesViewModel = viewModel()
                                LaunchedEffect(selectedRouteOption) {
                                    compareVm.setRoutes(searchOrigin, searchDestination, emptyList(), selectedRouteOption)
                                }
                                CompareRoutesScreen(
                                    viewModel = compareVm,
                                    onBack = {
                                        navigateBack()
                                    },
                                    onChooseRoute = { route ->
                                        if (route != null) selectedRouteOption = route
                                        navigateTo("reviewbooking")
                                    }
                                )
                            }
                            "recommendedroute" -> RecommendedRouteScreen(
                                onBack = {
                                    navigateBack()
                                },
                                onContinue = {
                                    navigateTo("transitservice")
                                }
                            )
                            "transitservice" -> TransitServiceScreen(
                                onBack = {
                                    navigateBack()
                                },
                                onContinueToBooking = {
                                    navigateTo("reviewbooking")
                                }
                            )
                            "reviewbooking" -> {
                                val reviewVm: ReviewBookingViewModel = viewModel()
                                LaunchedEffect(selectedRouteOption) {
                                    reviewVm.setBookingDetails(selectedRouteOption, searchOrigin, searchDestination)
                                }
                                ReviewBookingScreen(
                                    viewModel = reviewVm,
                                    onBack = {
                                        navigateBack()
                                    },
                                    onBookingSuccess = { booked ->
                                        activeTicketBooking = booked
                                        activeTicketTrip = null
                                        navigateTo("yourticket")
                                    },
                                    onConfirmAndPay = { route ->
                                        if (route != null) selectedRouteOption = route
                                    }
                                )
                            }

                            "yourticket" -> YourTicketScreen(
                                bookedJourney = activeTicketBooking,
                                trip = activeTicketTrip,
                                onBack = {
                                    navigateBack()
                                },
                                onStartJourney = {
                                    navigateTo("onyourway")
                                },
                                onOpenStopover = {
                                    navigateTo("aismartstopover")
                                }
                            )
                            "onyourway" -> OnYourWayScreen(
                                onBack = {
                                    navigateBack()
                                },
                                onViewTicket = {
                                    navigateTo("yourticket")
                                },
                                onSimulateDelay = {
                                    navigateTo("smarterway")
                                },
                                onCompleteJourney = {
                                    navigateTo("mytrips")
                                },
                                onViewPlaceDetails = { place ->
                                    selectedTouristPlace = place
                                    navigateTo("placedetail")
                                },
                                onOpenAiTravelAdvisor = {
                                    navigateTo("aitraveladvisor")
                                }
                            )
                            "smarterway" -> SmarterWayScreen(
                                onBack = {
                                    navigateBack()
                                },
                                onAcceptRoute = {
                                    navigateTo("onyourway")
                                },
                                onKeepRoute = {
                                    navigateTo("onyourway")
                                }
                            )
                            "mytrips" -> MyTripsScreen(
                                onOpenTicket = { trip ->
                                    activeTicketTrip = trip
                                    activeTicketBooking = null
                                    navigateTo("yourticket")
                                },
                                onOpenTripDetails = { trip ->
                                    activeTicketTrip = trip
                                    navigateTo("tripdetails")
                                },
                                onPlanNewJourney = {
                                    navigateTo("home")
                                },
                                onNavigateTab = { tab ->
                                    when (tab) {
                                        "Explore" -> navigateTab("home")
                                        "My trips" -> navigateTab("mytrips")
                                        "Saved" -> navigateTab("saved")
                                        "Profile" -> navigateTab("profile")
                                    }
                                }
                            )
                            "tripdetails" -> {
                                val currentTrip = activeTicketTrip ?: TripItem(
                                    journeyId = 5,
                                    userId = 1,
                                    origin = "Chennai Central",
                                    destination = "Marina Beach, Chennai",
                                    mode = "CMRL Blue Line Metro",
                                    routeTitle = "Corridor Express",
                                    durationMinutes = 18,
                                    distanceKm = 6.4,
                                    fare = 30.0,
                                    fareText = "₹30",
                                    status = "completed",
                                    journeyDate = "Today · 09:30 AM",
                                    bookingReference = "TN-MS-126F13"
                                )
                                TripDetailScreen(
                                    trip = currentTrip,
                                    onBack = {
                                        navigateBack()
                                    },
                                    onViewTicket = {
                                        activeTicketTrip = currentTrip
                                        activeTicketBooking = null
                                        navigateTo("yourticket")
                                    },
                                    onOpenPlaceDetail = { place ->
                                        selectedTouristPlace = place
                                        navigateTo("placedetail")
                                    }
                                )
                            }
                            "saved" -> SavedScreen(
                                onOpenPlaceDetail = { place ->
                                    selectedTouristPlace = place
                                    navigateTo("placedetail")
                                },
                                onPlanRoute = { origin, dest ->
                                    searchOrigin = origin
                                    searchDestination = dest
                                    navigateTo("routeresults")
                                },
                                onExploreMore = {
                                    navigateTo("home")
                                },
                                onNavigateTab = { tab ->
                                    when (tab) {
                                        "Explore" -> navigateTab("home")
                                        "My trips" -> navigateTab("mytrips")
                                        "Saved" -> navigateTab("saved")
                                        "Profile" -> navigateTab("profile")
                                    }
                                }
                            )
                            "profile" -> ProfileScreen(
                                onSignOut = {
                                    navigateTo("signin", clearTop = true)
                                },
                                onOpenTravelPreferences = {
                                    preferencesReturnScreen = "profile"
                                    navigateTo("preferences")
                                },
                                onOpenSavedPlaces = {
                                    navigateTo("saved")
                                },
                                onNavigateTab = { tab ->
                                    when (tab) {
                                        "Explore" -> navigateTab("home")
                                        "My trips" -> navigateTab("mytrips")
                                        "Saved" -> navigateTab("saved")
                                        "Profile" -> navigateTab("profile")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
