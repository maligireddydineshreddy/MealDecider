
 
📄 
PRODUCT DOCUMENT – MEAL DECIDER APP
 
⸻
 
🧠 1. APP OVERVIEW
Name (working):
MealDecider
Core Idea:
A minimal Android app that helps users (primarily moms) decide what to cook using:
* Preference-based weighted suggestions
* Time-based meal categorization
* Repetition control
* One-tap interaction
 
⸻
 
🎯 2. CORE FEATURES
✅ Meal Suggestion Engine
* Suggests one dish at a time
* Based on:
    * Category (Breakfast/Lunch/Dinner)
    * User preference (1–5)
    * Repetition rules
    * Hidden dishes excluded
 
⸻
 
✅ Time-Based Meal Detection
Time	Meal
3:00 AM – 11:30 AM	Breakfast
11:30 AM – 4:00 PM	Lunch
4:00 PM – 3:00 AM	Dinner
👉 User can override manually
 
⸻
 
✅ Preference System (Slider + Emoji)
Value	Emoji	Meaning
1	😐	Rarely
2	🙂	Okay
3	😊	Good
4	😋	Like it
5	😍	Love it
👉 Used internally as weight for random selection
 
⸻
 
✅ Repetition Control
* Default: 3 days
* Dropdown: 0–7 days + Custom
* Prevents recently eaten dishes
 
⸻
 
✅ Dish Management
* Add / Edit / Delete dishes
* Duplicate detection:
    * Ask user if same or different
* Naming format:
    * Free text (e.g., Chapati with chicken curry)
 
⸻
 
✅ Hidden Dishes
* User can hide dishes
* Hidden dishes:
    * Not shown in suggestions
* Manual unhide only
 
⸻
 
✅ Cook Tracking
* Button: “Cook this”
* Updates:
    * lastEatenDate
    * Meal log (for that day)
 
⸻
 
✅ Today’s Choice
* If already selected:
    * Show same dish again
    * Label: “Today’s choice”
* Still allow Shuffle
 
⸻
 
✅ Notifications (3 per day)
Meal	Time
Breakfast	6:00 AM
Lunch	12:00 PM
Dinner	6:30 PM
Behavior:
* Skip if already selected
* Simple message:
    * “What’s for breakfast?”
* Opens app with correct meal context
 
⸻
 
🧭 3. APP SCREENS
 
⸻
 
🏠 1. Home Screen
Purpose:
Main interaction screen
 
⸻
 
Layout:
Top
* “Meal Suggestion”
Center
* Button:
    * “What’s for Breakfast/Lunch/Dinner?”
After Click
* Suggestion card:
    * Dish name
    * Category
Bottom
* Buttons:
    * ✅ Cook this
    * 🔁 Shuffle
 
⸻
 
Behavior:
* Tap → generate suggestion
* Shuffle → new suggestion
* Cook → save selection
 
⸻
 
 
⸻
 
➕ 2. Add / Edit Dish Screen
Fields:
* Dish Name (with suggestions dropdown)
* Category (Breakfast/Lunch/Dinner)
* Preference slider (1–5 emojis)
 
⸻
 
Behavior:
* Detect duplicates
* Ask confirmation if similar
 
⸻
 
 
⸻
 
📋 3. Dish List Screen
Purpose:
Manage dishes
 
⸻
 
Features:
* List of dishes
* Sorted by: 👉 Preference (highest first)
 
⸻
 
Actions:
* Tap → Edit
* Swipe/Delete button → Delete
* Hide/Unhide toggle
 
⸻
 
Filter:
* Dropdown:
    * All
    * Breakfast
    * Lunch
    * Dinner
 
⸻
 
 
⸻
 
⚙️ 4. Settings Screen
Sections:
 
⸻
 
Repetition Control
* Dropdown:
    * 0–7 days
    * Custom input
 
⸻
 
Notifications
* Master toggle
* Individual:
    * Breakfast (time + enable)
    * Lunch (time + enable)
    * Dinner (time + enable)
 
⸻
 
 
⸻
 
🚀 5. Onboarding Screen
Flow:
1. Intro:
    * “Add dishes you like”
2. Explanation:
    * “We suggest meals for you”
3. CTA:
    * “Add First Dish”
 
⸻
 
 
⸻
 
🧠 4. DATA MODEL
 
⸻
 
Dish
* id
* name
* category
* preference
* lastEatenDate
* isHidden
 
⸻
 
MealLog
* date
* mealType
* dishId
 
⸻
 
Settings
* repetitionDays
* notification times
* notification toggles
 
⸻
 
 
⸻
 
⚙️ 5. CORE LOGIC
 
⸻
 
Suggestion Flow
1. Get dishes by category
2. Remove:
    * Hidden dishes
    * Recently eaten (based on repetition)
3. Apply weighted random
4. Return one dish
 
⸻
 
Weighted Random
* Higher preference → higher chance
* Not equal random
 
⸻
 
Repetition Logic
* Compare lastEatenDate with today
* Block if within limit
 
⸻
 
 
⸻
 
🔁 6. USER FLOW
 
⸻
 
Daily Flow:
1. Notification arrives
2. User opens app
3. Clicks button
4. Gets suggestion
5. Clicks “Cook this”
6. Done
 
⸻
 
 
⸻
 
⚠️ 7. EDGE CASES
* No dishes → ask to add
* < 3 dishes → show warning
* All blocked → show message
* Duplicate → ask user
* App reopened → show today’s choice
 
⸻
 
 
⸻
 
🚀 8. FUTURE SCOPE (NOT NOW)
* Image support
* Favorites
* Smart learning (auto weight adjustment)
* Grocery list
* Backup/export
 
⸻
 

