# CONVERSION_PLAN.md

| Original File Path | Composable Name | Target Type | Target Kotlin File | Target Layout File | Navigation | Notes |
| --- | --- | --- | --- | --- | --- | --- |
| `app/src/main/java/com/example/petadoption/screens/details/DetailsScreen.kt` | `DetailsScreen` | `Activity` | `DetailsActivity.java` | `activity_details.xml` | `Explicit Intent` | Converted to a Java Activity. Navigation from PetListActivity is implemented. |
| `app/src/main/java/com/example/petadoption/screens/SignUpScreen.kt` | `SignUpScreen` | `Activity` | `SignupActivity.java` | `activity_signup.xml` | `Explicit Intent` | Converted to a Java Activity with a visually identical XML layout. |
| `app/src/main/java/com/example/petadoption/screens/login/LoginScreen.kt` | `LoginScreen` | `Activity` | `LoginActivity.java` | `activity_login.xml` | `Explicit Intent` | Converted to a Java Activity. Navigation from SignupActivity is set up. |
| `app/src/main/java/com/example/petadoption/screens/welcome/WelcomeScreen.kt` | `WelcomeScreen` | `Activity` | `WelcomeActivity.java` | `activity_welcome.xml` | `No navigation implemented` | Converted to a Java Activity based on the provided screenshot. |
| `app/src/main/java/com/example/petadoption/screens/petlist/PetListScreen.kt` | `PetListScreen` | `Activity` | `PetListActivity.java` | `activity_pet_list.xml` | `Intent with category extra` | Converted to a Java Activity with a RecyclerView. Navigation from WelcomeActivity is set up. |
| External Map Project | `FullMapActivity` | `Activity` | `MapActivity.java` | `activity_map.xml` | `Explicit Intent` | Integrated from external project. Launched from WelcomeActivity. |