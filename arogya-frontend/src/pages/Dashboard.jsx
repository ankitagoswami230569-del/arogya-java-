import React from 'react';
import { useAuth } from '../context/AuthContext';
import Layout from '../components/Layout';
import UserDashboard from './UserDashboard';
import CounselorDashboard from './CounselorDashboard';
import AdminDashboard from './AdminDashboard';

/**
 * Dashboard router — renders the correct dashboard based on user role.
 */
const Dashboard = () => {
  const { isAdmin, isCounselor } = useAuth();

  return (
    <Layout>
      {isAdmin() ? <AdminDashboard /> : isCounselor() ? <CounselorDashboard /> : <UserDashboard />}
    </Layout>
  );
};

export default Dashboard;
