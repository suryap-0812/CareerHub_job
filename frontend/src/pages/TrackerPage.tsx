import { useEffect, useState } from 'react';
import { applicationApi } from '../api/applicationApi';
import type { Application, ApplicationStatusType } from '../types';
import TrackerBoard from '../components/tracker/TrackerBoard';
import { HiOutlineCollection, HiOutlineCalendar, HiOutlineClipboardCheck, HiOutlineStar } from 'react-icons/hi';
import toast from 'react-hot-toast';
import './TrackerPage.css';

export default function TrackerPage() {
  const [applications, setApplications] = useState<Application[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  const fetchTrackerData = async () => {
    try {
      setIsLoading(true);
      const data = await applicationApi.getApplications();
      setApplications(data);
    } catch (error) {
      toast.error('Failed to load tracked applications');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchTrackerData();
  }, []);

  const handleUpdateStatus = async (id: number, newStatus: ApplicationStatusType) => {
    try {
      // Optimistic UI update
      setApplications((prev) =>
        prev.map((app) => (app.id === id ? { ...app, status: newStatus } : app))
      );
      
      await applicationApi.updateApplication(id, { status: newStatus });
      toast.success(`Application stage updated`);
    } catch (error) {
      toast.error('Failed to update stage');
      fetchTrackerData(); // Rollback
    }
  };

  const handleUpdateNotes = async (id: number, notes: string) => {
    try {
      setApplications((prev) =>
        prev.map((app) => (app.id === id ? { ...app, notes } : app))
      );
      await applicationApi.updateApplication(id, { notes });
      toast.success('Notes saved');
    } catch (error) {
      toast.error('Failed to save notes');
      fetchTrackerData(); // Rollback
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Are you sure you want to stop tracking this job application?')) {
      return;
    }
    try {
      await applicationApi.deleteApplication(id);
      setApplications((prev) => prev.filter((app) => app.id !== id));
      toast.success('Application removed from tracker');
    } catch (error) {
      toast.error('Failed to delete tracking entry');
    }
  };

  // Helper stats
  const totalApps = applications.length;
  const interviewsCount = applications.filter((a) => a.status === 'INTERVIEW').length;
  const offersCount = applications.filter((a) => a.status === 'OFFER').length;

  return (
    <div className="page-wrapper tracker-page">
      <div className="glow-orb glow-orb-1"></div>
      <div className="glow-orb glow-orb-2"></div>

      <div className="page-content container">
        <div className="tracker-page-header">
          <div>
            <h1 className="page-title">Application Tracker</h1>
            <p className="page-subtitle">
              Manage your job pipeline. Move cards between stages to log your progress.
            </p>
          </div>

          {/* Stats Bar */}
          {totalApps > 0 && (
            <div className="tracker-stats-bar glass-card">
              <div className="tracker-stat-widget">
                <HiOutlineCollection className="widget-icon primary" />
                <div>
                  <span className="widget-val">{totalApps}</span>
                  <span className="widget-label">Total Applications</span>
                </div>
              </div>
              <div className="tracker-stat-widget">
                <HiOutlineCalendar className="widget-icon purple" />
                <div>
                  <span className="widget-val">{interviewsCount}</span>
                  <span className="widget-label">Interviews</span>
                </div>
              </div>
              <div className="tracker-stat-widget">
                <HiOutlineStar className="widget-icon success" />
                <div>
                  <span className="widget-val">{offersCount}</span>
                  <span className="widget-label">Offers</span>
                </div>
              </div>
            </div>
          )}
        </div>

        {/* Content Board */}
        {isLoading ? (
          <div className="tracker-loading">
            <div className="spinner" />
          </div>
        ) : applications.length === 0 ? (
          <div className="empty-state glass-card">
            <div className="empty-state-icon">
              <HiOutlineClipboardCheck />
            </div>
            <h3 className="empty-state-title">Your Pipeline is Empty</h3>
            <p className="empty-state-text">
              Go to the Jobs page and click "Add to Kanban Tracker" on any listing to begin tracking your applications.
            </p>
          </div>
        ) : (
          <TrackerBoard
            applications={applications}
            onUpdateStatus={handleUpdateStatus}
            onUpdateNotes={handleUpdateNotes}
            onDelete={handleDelete}
          />
        )}
      </div>
    </div>
  );
}
