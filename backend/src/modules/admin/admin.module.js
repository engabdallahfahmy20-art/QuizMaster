const DashboardRepository = require("./dashboard/dashboard.repository");
const DashboardService = require("./dashboard/dashboard.service");
const DashboardController = require("./dashboard/dashboard.controller");

const ActivitiesRepository = require("./activities/activities.repository");
const ActivitiesService = require("./activities/activities.service");
const ActivitiesController = require("./activities/activities.controller");

const AdminStudentsRepository = require("./students/admin-students.repository");
const AdminStudentsService = require("./students/admin-students.service");
const AdminStudentsController = require("./students/admin-students.controller");

const CoursesRepository = require("../courses/courses.repository");
const AdminCoursesRepository = require("./courses/admin-courses.repository");
const AdminCoursesService = require("./courses/admin-courses.service");
const AdminCoursesController = require("./courses/admin-courses.controller");

const dashboardRepository = new DashboardRepository();
const dashboardService = new DashboardService(dashboardRepository);
const dashboardController = new DashboardController(dashboardService);

const activitiesRepository = new ActivitiesRepository();
const activitiesService = new ActivitiesService(activitiesRepository);
const activitiesController = new ActivitiesController(activitiesService);

const studentsRepository = new AdminStudentsRepository();
const studentsService = new AdminStudentsService(studentsRepository);
const studentsController = new AdminStudentsController(studentsService);

const coursesRepository = new AdminCoursesRepository(new CoursesRepository());
const coursesService = new AdminCoursesService(coursesRepository);
const coursesController = new AdminCoursesController(coursesService);

module.exports = {
  dashboardController,
  activitiesController,
  studentsController,
  coursesController,
};
