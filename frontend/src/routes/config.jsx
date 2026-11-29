import { BarChart3, Bell, CalendarCheck, CalendarDays, ClipboardList, FileDown, GraduationCap, KeyRound, LayoutDashboard, School, Users, UserCog, Wallet } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import AdminDashboard from '../pages/admin/AdminDashboard';
import TeacherDashboard from '../pages/teacher/TeacherDashboard';
import StudentDashboard from '../pages/student/StudentDashboard';
import ParentDashboard from '../pages/parent/ParentDashboard';
import Students from '../pages/admin/Students';
import Teachers from '../pages/admin/Teachers';
import Academics from '../pages/admin/Academics';
import UsersPage from '../pages/admin/Users';
import Reports from '../pages/admin/Reports';
import FeesAdmin from '../pages/admin/Fees';
import ExamsAdmin from '../pages/admin/Exams';
import MarkAttendance from '../pages/teacher/MarkAttendance';
import Marks from '../pages/teacher/Marks';
import MyAttendance from '../pages/student/MyAttendance';
import MyFees from '../pages/student/MyFees';
import MyResults from '../pages/student/MyResults';
import Timetable from '../pages/Timetable';
import Announcements from '../pages/Announcements';
import Profile from '../pages/Profile';

const ADMIN = ['ADMIN', 'SUPER_ADMIN'];
const STAFF = [...ADMIN, 'TEACHER'];
const ALL = [...STAFF, 'STUDENT', 'PARENT'];

const Dashboard = () => {
  const { isAdmin, isTeacher, isStudent } = useAuth();
  return isAdmin ? <AdminDashboard /> : isTeacher ? <TeacherDashboard /> : isStudent ? <StudentDashboard /> : <ParentDashboard />;
};
const Attendance = () => { const { isAdmin, isTeacher } = useAuth(); return isAdmin || isTeacher ? <MarkAttendance /> : <MyAttendance />; };
const Fees = () => { const { isAdmin } = useAuth(); return isAdmin ? <FeesAdmin /> : <MyFees />; };
const Exams = () => { const { isAdmin, isTeacher } = useAuth(); return isAdmin ? <ExamsAdmin /> : isTeacher ? <Marks /> : <MyResults />; };

/** One table drives both the router and the sidebar. */
export const pages = [
  { path: 'dashboard', label: 'Dashboard', icon: LayoutDashboard, roles: ALL, element: <Dashboard /> },
  { path: 'students', label: 'Students', icon: GraduationCap, roles: STAFF, element: <Students /> },
  { path: 'teachers', label: 'Teachers', icon: Users, roles: ADMIN, element: <Teachers /> },
  { path: 'academics', label: 'Classes & Subjects', icon: School, roles: ADMIN, element: <Academics /> },
  { path: 'attendance', label: 'Attendance', icon: CalendarCheck, roles: ALL, element: <Attendance /> },
  { path: 'fees', label: 'Fees', icon: Wallet, roles: [...ADMIN, 'STUDENT', 'PARENT'], element: <Fees /> },
  { path: 'exams', label: 'Exams & Results', icon: ClipboardList, roles: ALL, element: <Exams /> },
  { path: 'timetable', label: 'Timetable', icon: CalendarDays, roles: ALL, element: <Timetable /> },
  { path: 'announcements', label: 'Announcements', icon: Bell, roles: ALL, element: <Announcements /> },
  { path: 'users', label: 'User Accounts', icon: UserCog, roles: ADMIN, element: <UsersPage /> },
  { path: 'reports', label: 'Reports', icon: FileDown, roles: ADMIN, element: <Reports /> },
  { path: 'profile', label: 'Password & Profile', icon: KeyRound, roles: ALL, element: <Profile /> },
];
