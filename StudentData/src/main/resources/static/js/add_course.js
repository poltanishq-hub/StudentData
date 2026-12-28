
document.addEventListener("DOMContentLoaded", function () {

    const courseInput = document.getElementById("add-course");
    const termInput = document.getElementById("add-term");
    const campusInput = document.getElementById("add-campus");

    const suggestionsContainer =
        document.getElementById("courseSuggestions");

    const searchMessage =
        document.getElementById("courseSearchMessage");

    const addCourseForm =
        document.getElementById("addCourseForm");

    const scrollStorageKey = "studentDataDashboardScrollY";

    let selectedCourseCode = null;
    let searchTimeout = null;


    /* =====================================================
       RESTORE PREVIOUS SCROLL POSITION AFTER PAGE RELOAD
       ===================================================== */

    const savedScrollPosition =
        sessionStorage.getItem(scrollStorageKey);

    if (savedScrollPosition !== null) {

        sessionStorage.removeItem(scrollStorageKey);

        const previousPosition = Number(savedScrollPosition);

        if (Number.isFinite(previousPosition)) {

            requestAnimationFrame(function () {

                requestAnimationFrame(function () {

                    window.scrollTo(0, previousPosition);

                });

            });

        }

    }


    /* =====================================================
       COURSE FORM VALIDATION AND SEARCH
       ===================================================== */

    if (!courseInput || !termInput || !campusInput ||
        !suggestionsContainer || !addCourseForm) {

        return;

    }


    function clearSuggestions() {

        suggestionsContainer.replaceChildren();

    }


    function searchCourses() {

        const search = courseInput.value.trim();
        const term = termInput.value;
        const campus = campusInput.value;

        clearSuggestions();
        selectedCourseCode = null;

        if (search.length < 2) {

            searchMessage.textContent =
                "Enter at least two characters to search.";

            return;

        }

        if (!term || !campus) {

            searchMessage.textContent =
                "Select an academic term and campus first.";

            return;

        }

        searchMessage.textContent = "Searching...";

        const params = new URLSearchParams({

            courseTerm: term,
            courseCampus: campus,
            search: search

        });

        fetch(`/course-suggestions?${params.toString()}`)

            .then(response => {

                if (!response.ok) {

                    throw new Error(
                        "Could not retrieve course suggestions."
                    );

                }

                return response.json();

            })

            .then(courses => {

                clearSuggestions();

                if (courses.length === 0) {

                    searchMessage.textContent =
                        "No matching courses found.";

                    return;

                }

                searchMessage.textContent =
                    "Select a course from the suggestions.";

                courses.forEach(course => {

                    const suggestion =
                        document.createElement("button");

                    suggestion.type = "button";
                    suggestion.className = "course-suggestion";

                    const code =
                        document.createElement("strong");

                    code.textContent = course.courseCode;

                    const name =
                        document.createElement("span");

                    name.textContent = course.courseName;

                    suggestion.appendChild(code);
                    suggestion.appendChild(name);

                    suggestion.addEventListener("click", function () {

                        courseInput.value = course.courseCode;

                        selectedCourseCode = course.courseCode;

                        clearSuggestions();

                        searchMessage.textContent =
                            `${course.courseCode} selected.`;

                    });

                    suggestionsContainer.appendChild(suggestion);

                });

            })

            .catch(error => {

                clearSuggestions();

                searchMessage.textContent =
                    "Unable to load suggestions. Please try again.";

                console.error(error);

            });

    }


    /* =====================================================
       SEARCH INPUT EVENTS
       ===================================================== */

    courseInput.addEventListener("input", function () {

        selectedCourseCode = null;

        clearTimeout(searchTimeout);

        searchTimeout = setTimeout(searchCourses, 300);

    });


    termInput.addEventListener("change", function () {

        selectedCourseCode = null;

        clearSuggestions();

        searchCourses();

    });


    campusInput.addEventListener("change", function () {

        selectedCourseCode = null;

        clearSuggestions();

        searchCourses();

    });


    /* =====================================================
       ADD COURSE VALIDATION
       ===================================================== */

    addCourseForm.addEventListener("submit", function (event) {

        if (!selectedCourseCode ||
            courseInput.value.trim().toUpperCase() !== selectedCourseCode) {

            event.preventDefault();

            searchMessage.textContent =
                "Please select a course from the suggestions before adding it.";

        }

    });


    /* =====================================================
       SAVE SCROLL POSITION BEFORE COURSE FORM SUBMISSION
       ===================================================== */

    const courseActionPaths = [
        "/add-course",
        "/remove-course",
        "/save-courses"
    ];

    document.querySelectorAll("form").forEach(form => {

        const actionPath =
            new URL(form.action, window.location.href).pathname;

        if (!courseActionPaths.includes(actionPath)) {
            return;
        }

        form.addEventListener("submit", function (event) {

            // Do not save a position if another submit handler
            // has already cancelled the submission.
            if (event.defaultPrevented) {
                return;
            }

            sessionStorage.setItem(
                scrollStorageKey,
                String(window.scrollY)
            );

        });

    });

});
