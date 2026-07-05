import { useState } from 'react';
import type { Application, ApplicationStatusType } from '../../types';
import { formatDate } from '../../utils/formatDate';
import {
  HiOutlineTrash,
  HiOutlineChevronLeft,
  HiOutlineChevronRight,
  HiOutlinePencilAlt,
  HiOutlineCalendar,
  HiOutlineChatAlt2,
} from 'react-icons/hi';
import './TrackerCard.css';

interface TrackerCardProps {
  application: Application;
  onUpdateStatus: (id: number, newStatus: ApplicationStatusType) => void;
  onUpdateNotes: (id: number, notes: string) => void;
  onDelete: (id: number) => void;
}

const STAGES: ApplicationStatusType[] = [
  'WISHLIST',
  'APPLIED',
  'ASSESSMENT',
  'INTERVIEW',
  'OFFER',
  'REJECTED',
  'WITHDRAWN',
];

export default function TrackerCard({
  application,
  onUpdateStatus,
  onUpdateNotes,
  onDelete,
}: TrackerCardProps) {
  const [isEditingNotes, setIsEditingNotes] = useState(false);
  const [notesText, setNotesText] = useState(application.notes || '');

  const currentStageIndex = STAGES.indexOf(application.status);

  const handlePrevStage = () => {
    if (currentStageIndex > 0) {
      onUpdateStatus(application.id, STAGES[currentStageIndex - 1]);
    }
  };

  const handleNextStage = () => {
    if (currentStageIndex < STAGES.length - 1) {
      onUpdateStatus(application.id, STAGES[currentStageIndex + 1]);
    }
  };

  const handleSaveNotes = () => {
    onUpdateNotes(application.id, notesText);
    setIsEditingNotes(false);
  };

  return (
    <div className={`tracker-card status-${application.status.toLowerCase()}`}>
      <div className="tracker-card-header">
        <h4 className="tracker-card-title">{application.job.title}</h4>
        <span className="tracker-card-company">{application.job.company.name}</span>
      </div>

      <div className="tracker-card-body">
        {application.job.location && (
          <div className="tracker-card-meta-line">
            <span>{application.job.location}</span>
            <span className="separator">•</span>
            <span>{application.job.employmentType}</span>
          </div>
        )}

        {/* Interview Date badge */}
        {application.interviewDate && (
          <div className="tracker-card-interview-badge">
            <HiOutlineCalendar className="badge-icon" />
            <span>Interview: {formatDate(application.interviewDate)}</span>
          </div>
        )}

        {/* Notes Section */}
        <div className="tracker-card-notes">
          {isEditingNotes ? (
            <div className="notes-edit-block">
              <textarea
                value={notesText}
                onChange={(e) => setNotesText(e.target.value)}
                placeholder="Add notes (e.g. interviewer email, salary discussion)..."
                rows={2}
                className="notes-textarea"
              />
              <div className="notes-edit-actions">
                <button onClick={handleSaveNotes} className="btn-notes-save">Save</button>
                <button onClick={() => setIsEditingNotes(false)} className="btn-notes-cancel">Cancel</button>
              </div>
            </div>
          ) : (
            <div className="notes-view-block">
              <p className="notes-text">
                {application.notes ? (
                  <>
                    <HiOutlineChatAlt2 className="notes-icon-inline" /> {application.notes}
                  </>
                ) : (
                  <span className="no-notes-placeholder">No notes added yet</span>
                )}
              </p>
              <button
                onClick={() => setIsEditingNotes(true)}
                className="btn-edit-notes"
                title="Edit Notes"
              >
                <HiOutlinePencilAlt />
              </button>
            </div>
          )}
        </div>
      </div>

      {/* Card Footer Actions */}
      <div className="tracker-card-footer">
        <button
          onClick={handlePrevStage}
          disabled={currentStageIndex === 0}
          className="btn-card-action"
          title="Move Back"
        >
          <HiOutlineChevronLeft />
        </button>

        <button
          onClick={() => onDelete(application.id)}
          className="btn-card-action btn-delete-action"
          title="Remove Application"
        >
          <HiOutlineTrash />
        </button>

        <button
          onClick={handleNextStage}
          disabled={currentStageIndex === STAGES.length - 1}
          className="btn-card-action"
          title="Move Forward"
        >
          <HiOutlineChevronRight />
        </button>
      </div>
    </div>
  );
}
