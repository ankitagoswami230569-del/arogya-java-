import React from 'react';
import Sidebar from './Sidebar';
import Navbar from './Navbar';

/**
 * Main layout wrapper — sidebar + navbar + content area.
 */
const Layout = ({ children }) => {
  return (
    <div>
      <Sidebar />
      <Navbar />
      <main className="main-content" style={{ marginTop: '64px' }}>
        {children}
      </main>
    </div>
  );
};

export default Layout;
