import { useState, useEffect } from 'react';
import './styles/ActivityGroups.css';
import { useNavigate } from 'react-router-dom';
import api from '../services/api.js';

function ActivityGroups({ user, darkMode }) {
  const navigate = useNavigate();
  const [groups, setGroups] = useState([]);
  const [filteredGroups, setFilteredGroups] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState('ALL');
  const [loading, setLoading] = useState(true);

  const categories = [
    { id: 'ALL', name: 'All Groups', icon: '🌍' },
    { id: 'TREKKING', name: 'Trekking', icon: '🏔️' },
    { id: 'HIKING', name: 'Hiking', icon: '🥾' },
    { id: 'CAMPING', name: 'Camping', icon: '⛺' },
    { id: 'ROAD_TRIPS', name: 'Road Trips', icon: '🚗' },
    { id: 'CULTURAL_TOURS', name: 'Cultural Tours', icon: '🏛️' },
    { id: 'BEACH', name: 'Beach', icon: '🏖️' },
  ];

  useEffect(() => {
    fetchGroups();
  }, []);

  useEffect(() => {
    filterGroups();
  }, [selectedCategory, groups]);

  const fetchGroups = async () => {
    setLoading(true);
    try {
      const res = await api.get('/groups');
      if (res?.success) {
        setGroups(res.data || []);
      }
    } catch (error) {
      console.error('Error fetching groups:', error);
    } finally {
      setLoading(false);
    }
  };

  const filterGroups = () => {
    if (selectedCategory === 'ALL') {
      setFilteredGroups(groups);
    } else {
      setFilteredGroups(groups.filter(group => group.category === selectedCategory));
    }
  };

  const backButtonStyle = {
    display: 'flex',
    alignItems: 'center',
    gap: '8px',
    background: darkMode ? '#1e293b' : '#ffffff',
    border: `2px solid ${darkMode ? '#334155' : '#e2e8f0'}`,
    padding: '10px 20px',
    borderRadius: '12px',
    cursor: 'pointer',
    fontSize: '15px',
    fontWeight: '600',
    color: darkMode ? '#f1f5f9' : '#1e293b',
    transition: 'all 0.3s ease',
    marginBottom: '20px'
  };

  if (loading) {
    return (
      <div className="groups-loading">
        <div className="spinner" style={{ width: '50px', height: '50px', border: '4px solid rgba(102, 126, 234, 0.2)', borderTopColor: '#667eea', borderRadius: '50%', animation: 'spin 1s linear infinite', margin: '0 auto 16px' }}></div>
        <div>Loading groups...</div>
      </div>
    );
  }

  return (
    <div className={`activity-groups-container ${darkMode ? 'dark-mode' : ''}`}>
      {/* Page Background */}
      <div className="page-background"></div>

      {/* Header with Back Button & Logo */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <button 
          style={backButtonStyle}
          onClick={() => navigate("/")}
          onMouseEnter={(e) => e.target.style.borderColor = '#667eea'}
          onMouseLeave={(e) => e.target.style.borderColor = darkMode ? '#334155' : '#e2e8f0'}
        >
          <span>←</span>
          <span>Back to Home</span>
        </button>
        
        <div className="logo" onClick={() => navigate('/')} style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '8px', fontSize: '1.5rem', fontWeight: '700', color: '#667eea' }}>
          <span className="logo-icon">✈️</span>
          <span className="logo-text">ShareWay</span>
        </div>
      </div>

      {/* Header */}
      <div className="groups-header">
        <h1 className="groups-title">👥 Activity Groups</h1>
        <p className="groups-subtitle">
          Join travel communities and connect with fellow adventurers
        </p>
      </div>

      {/* Category Filter */}
      <div className="category-filter">
        {categories.map((category) => (
          <button
            key={category.id}
            onClick={() => setSelectedCategory(category.id)}
            className={`category-btn ${selectedCategory === category.id ? 'active' : ''}`}
          >
            <span>{category.icon}</span>
            <span>{category.name}</span>
          </button>
        ))}
      </div>

      {/* Groups Grid */}
      <div className="groups-grid">
        {filteredGroups.length === 0 ? (
          <div className="empty-groups">
            <div style={{ fontSize: '80px', marginBottom: '20px', opacity: 0.5 }}>🌍</div>
            <h3>No groups found in this category</h3>
            <p>Try selecting a different category</p>
          </div>
        ) : (
          filteredGroups.map((group) => (
            <div
              key={group.id}
              className="group-item"
              onClick={() => navigate(`/groups/${group.id}`)}
            >
              {/* Category Header */}
              <div className="group-item-header">
                <span className="group-item-icon">
                  {categories.find(c => c.id === group.category)?.icon || '🌍'}
                </span>
                <span className="group-item-badge">{group.category}</span>
              </div>
              <h3 className="group-item-title">{group.name}</h3>

              {/* Group Info */}
              <div className="group-item-body">
                <p className="group-item-description">{group.description}</p>

                <div className="group-item-stats">
                  <span>👥 {group.memberCount || 0} members</span>
                  <span>📝 {group.blogCount || 0} blogs</span>
                </div>

                <button className="group-item-btn">
                  View Details →
                </button>
              </div>
            </div>
          ))
        )}
      </div>

      <style>{`
        @keyframes spin {
          to { transform: rotate(360deg); }
        }
        
        .group-item:hover {
          transform: translateY(-4px);
          box-shadow: 0 12px 24px rgba(0, 0, 0, 0.2);
        }
      `}</style>
    </div>
  );
}

export default ActivityGroups;