# Recommendation Engine — Stage 1
## Overview
Stage 1 implements mandatory hard-constraint filtering for
the BBSR Explore recommendation engine.
The engine excludes ineligible venues before scoring and
ranking. Only venues satisfying all mandatory constraints
are returned for subsequent recommendation stages.
## Architecture
The implementation consists of:
- RecommendationRequest
- ConstraintFilter interface
- Seven individual constraint filters
- ConstraintFilterPipeline
- RecommendationService
### Processing Flow
1. Receive and validate the recommendation request.
2. Merge saved mandatory user preferences, when applicable.
3. Retrieve active places from the database.
4. Apply all mandatory constraint filters.
5. Return eligible places for future scoring and ranking.
If no venue satisfies all constraints, an empty list is
returned.
## Hard Constraints
| Filter | Description |
|---|---|
| BudgetFilter | Ensures maximum venue price does not exceed the user's budget. |
| DistanceFilter | Calculates straight-line distance using the Haversine formula. |
| TimeWindowFilter | Ensures estimated visit duration fits within the available time. |
| GroupSizeFilter | Ensures the venue can accommodate the requested group size. |
| CategoryFilter | Matches venues against requested category IDs. |
| OpeningHoursFilter | Ensures a sufficient continuous opening interval is available. |
| MandatoryPreferencesFilter | Enforces required accessibility, parking and restroom availability. |
Inactive venues are excluded by the filter pipeline.
## Recommendation Request
| Field | Validation |
|---|---|
| budgetMax | Required, non-negative |
| maxDistanceKm | Greater than 0 and at most 100 km |
| latitude | Between -90 and 90 |
| longitude | Between -180 and 180 |
| availableFrom | Required start date and time |
| availableUntil | Must be after availableFrom |
| groupSize | Minimum 1 |
| requiredCategoryIds | Optional, maximum 20 positive category IDs |
| requiresAccessibility | Required boolean |
| requiresParking | Required boolean |
| requiresRestroom | Required boolean |
## Saved User Preferences
RecommendationService supports merging request constraints
with saved user profile settings.
- The stricter budget limit is applied.
- The stricter maximum distance is applied.
- Accessibility is mandatory if required by either the
  request or saved profile.
- Other request constraints remain unchanged.
- If no saved profile exists, the original request is used.
Saved category preferences are not automatically treated
as mandatory category constraints.
## Database Migration
Migration file:
`database/migrations/V3__add_place_recommendation_fields.sql`
The migration adds the following columns to the places table:
| Column | Type | Nullable |
|---|---|---|
| estimated_visit_duration_minutes | INT | Yes |
| max_group_size | INT | Yes |
Both fields must contain positive values when provided.
Flyway automatically applies the migration.
Hibernate validates the resulting schema.
## Opening Hours
Opening hours are read from the existing JSON field.
The filter supports:
- Day-specific opening hours
- Multiple opening intervals
- Overnight opening hours
- Double-encoded JSON values
- Closed venues
- Missing or invalid opening hours
A venue must provide a continuous opening interval long
enough to accommodate its estimated visit duration.
## Testing
The implementation includes 85 new unit tests.
| Test Suite | Tests Passed |
|---|---:|
| BudgetFilterTest | 5 |
| DistanceFilterTest | 5 |
| TimeWindowFilterTest | 6 |
| GroupSizeFilterTest | 6 |
| CategoryFilterTest | 7 |
| OpeningHoursFilterTest | 12 |
| MandatoryPreferencesFilterTest | 10 |
| ConstraintFilterPipelineTest | 14 |
| RecommendationServiceTest | 7 |
| RecommendationRequestTest | 13 |
| Total | 85 |
### Full Project Test Results
- Tests run: 149
- Failures: 0
- Errors: 0
- Skipped: 0
- Build status: SUCCESS
MySQL integration tests were enabled using the
RUN_MYSQL_TESTS environment variable.
Flyway migrations V1, V2 and V3 were verified successfully
on the existing MySQL test database.
### Running Tests
From the backend directory on Windows:
```powershell
.\mvnw.cmd test
```
For MySQL integration tests, configure RUN_MYSQL_TESTS=true,
TEST_DB_URL, DB_USERNAME and DB_PASSWORD using local
environment variables before running the tests.
Use a separate test database. Do not commit credentials.
## Implementation Assumptions and Limitations
- Distance is calculated as straight-line distance,
  not road or travel distance.
- Maximum venue price is compared directly against the
  budget. Group-based pricing is not calculated.
- Travel time is not included in estimated visit duration.
- Multiple requested categories use OR matching.
- Missing mandatory venue information causes exclusion.
- Existing venues require verified visit duration and
  group capacity data before they can qualify.
- Opening hours and request times are assumed to use
  the same local time zone.
- Separate opening intervals are not merged.
- The 100 km distance limit is an implementation decision.
- Fresh empty-database migration testing remains pending.
- Future authenticated API integration must obtain the
  user ID from the authenticated identity.
## Future Scope
- Recommendation scoring and ranking
- Soft preference weighting
- Route-based distance and travel time
- Recommendation API integration
- Verified venue data enrichment
Stage 1 is responsible only for mandatory constraint
filtering before ranking.