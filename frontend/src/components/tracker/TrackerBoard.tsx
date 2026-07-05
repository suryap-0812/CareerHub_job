import type { Application, ApplicationStatusType } from '../../types';
import TrackerColumn from './TrackerColumn';
import './TrackerBoard.css';

interface TrackerBoardProps {
  applications: Application[];
  onUpdateStatus: (id: number, newStatus: ApplicationStatusType) => void;
  onUpdateNotes: (id: number, notes: string) => void;
  onDelete: (id: number) => void;
}

const COLUMNS: { title: string; status: ApplicationStatusType }[] = [
  { title: 'Wishlist', status: 'WISHLIST' },
  { title: 'Applied', status: 'APPLIED' },
  { title: 'Assessment', status: 'ASSESSMENT' },
  { title: 'Interviewing', status: 'INTERVIEW' },
  { title: 'Offers Received', status: 'OFFER' },
  { title: 'Rejected', status: 'REJECTED' },
  { title: 'Withdrawn', status: 'WITHDRAWN' },
];

export default function TrackerBoard({
  applications,
  onUpdateStatus,
  onUpdateNotes,
  onDelete,
}: TrackerBoardProps) {
  // Helper to filter applications by column status
  const getAppsForStatus = (status: ApplicationStatusType) => {
    return applications.filter((app) => app.status === status);
  };

  return (
    <div className="tracker-board-scroll-container">
      <div className="tracker-board">
        {COLUMNS.map((col) => (
          <TrackerColumn
            key={col.status}
            title={col.title}
            status={col.status}
            applications={getAppsForStatus(col.status)}
            onUpdateStatus={onUpdateStatus}
            onUpdateNotes={onUpdateNotes}
            onDelete={onDelete}
          />
        ))}
      </div>
    </div>
  );
}
