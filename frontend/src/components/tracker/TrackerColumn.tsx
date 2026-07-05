import type { Application, ApplicationStatusType } from '../../types';
import TrackerCard from './TrackerCard';
import './TrackerColumn.css';

interface TrackerColumnProps {
  title: string;
  status: ApplicationStatusType;
  applications: Application[];
  onUpdateStatus: (id: number, newStatus: ApplicationStatusType) => void;
  onUpdateNotes: (id: number, notes: string) => void;
  onDelete: (id: number) => void;
}

export default function TrackerColumn({
  title,
  status,
  applications,
  onUpdateStatus,
  onUpdateNotes,
  onDelete,
}: TrackerColumnProps) {
  return (
    <div className={`tracker-column status-${status.toLowerCase()}`}>
      <div className="tracker-column-header">
        <div className="tracker-column-title-group">
          <span className="column-dot"></span>
          <h3 className="column-title">{title}</h3>
        </div>
        <span className="column-count-badge">{applications.length}</span>
      </div>

      <div className="tracker-column-cards">
        {applications.length === 0 ? (
          <div className="column-empty-placeholder">
            <span>Drop jobs here</span>
          </div>
        ) : (
          applications.map((app) => (
            <TrackerCard
              key={app.id}
              application={app}
              onUpdateStatus={onUpdateStatus}
              onUpdateNotes={onUpdateNotes}
              onDelete={onDelete}
            />
          ))
        )}
      </div>
    </div>
  );
}
