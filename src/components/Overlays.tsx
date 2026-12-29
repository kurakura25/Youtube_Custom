import React, { useEffect, useState } from 'react';
import {
  BellOff,
  Bookmark,
  Check,
  Copy,
  FolderGit2,
  Heart,
  Share2,
  X,
} from 'lucide-react';
import { ANDROID_PROJECT_SUMMARY } from '../data/sampleData';
import { AppNotification, Channel, UserProfile, Video } from '../types';

export function ToastBanner({ message }: { message: string | null }) {
  if (!message) return null;
  return (
    <div
      role="status"
      aria-live="polite"
      className="animate-toast-pop fixed bottom-20 left-1/2 z-50 flex items-center gap-2 rounded-xl bg-[#0F0F10] px-4 py-2.5 text-sm font-medium text-white shadow-lg dark:bg-[#F5F5F7] dark:text-[#0F0F10] lg:bottom-8"
    >
      <Check className="h-4 w-4 text-[#E52D27]" />
      <span className="whitespace-nowrap">{message}</span>
    </div>
  );
}

interface SheetShellProps {
  title: string;
  onClose: () => void;
  children: React.ReactNode;
}

export function SheetShell({ title, onClose, children }: SheetShellProps) {
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onClose]);

  return (
    <div
      className="fixed inset-0 z-50 flex items-end justify-center bg-black/50 backdrop-blur-[2px] sm:items-center sm:p-4"
      onClick={onClose}
    >
      <div
        className="animate-sheet-up max-h-[85vh] w-full max-w-lg overflow-hidden rounded-t-3xl bg-white text-[#0F0F10] shadow-2xl dark:bg-[#1A1A1F] dark:text-[#F5F5F7] sm:rounded-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="mx-auto mt-2.5 h-1.5 w-10 rounded-full bg-zinc-300 dark:bg-zinc-700 sm:hidden" />
        <div className="flex items-center justify-between border-b border-zinc-200 px-5 py-3.5 dark:border-zinc-800">
          <h3 className="font-display text-base font-bold">{title}</h3>
          <button
            type="button"
            onClick={onClose}
            aria-label="Đóng"
            className="flex h-9 w-9 items-center justify-center rounded-full text-zinc-600 transition-colors hover:bg-zinc-100 hover:text-zinc-900 dark:text-zinc-400 dark:hover:bg-zinc-800 dark:hover:text-white"
          >
            <X className="h-5 w-5" />
          </button>
        </div>
        <div className="max-h-[70vh] overflow-y-auto">{children}</div>
      </div>
    </div>
  );
}

export function VideoOptionsSheet({
  video,
  isSaved,
  isFavorite,
  onToggleSave,
  onToggleFavorite,
  onShare,
  onClose,
}: {
  video: Video;
  isSaved: boolean;
  isFavorite: boolean;
  onToggleSave: () => void;
  onToggleFavorite: () => void;
  onShare: () => void;
  onClose: () => void;
}) {
  return (
    <SheetShell title="Tùy chọn video" onClose={onClose}>
      <div className="px-5 py-3 text-sm font-medium text-zinc-600 dark:text-zinc-400">
        {video.title}
      </div>
      <div className="divide-y divide-zinc-200 border-t border-zinc-200 dark:divide-zinc-800 dark:border-zinc-800">
        <button
          type="button"
          onClick={() => {
            onToggleSave();
            onClose();
          }}
          className="flex min-h-[52px] w-full items-center gap-3.5 px-5 py-3 text-left text-sm font-medium transition-colors hover:bg-zinc-50 dark:hover:bg-zinc-800/60"
        >
          <Bookmark
            className={`h-5 w-5 ${isSaved ? 'fill-[#E52D27] text-[#E52D27]' : ''}`}
          />
          <span>{isSaved ? 'Xóa khỏi danh sách xem sau' : 'Lưu vào xem sau'}</span>
        </button>
        <button
          type="button"
          onClick={() => {
            onToggleFavorite();
            onClose();
          }}
          className="flex min-h-[52px] w-full items-center gap-3.5 px-5 py-3 text-left text-sm font-medium transition-colors hover:bg-zinc-50 dark:hover:bg-zinc-800/60"
        >
          <Heart
            className={`h-5 w-5 ${isFavorite ? 'fill-[#E52D27] text-[#E52D27]' : ''}`}
          />
          <span>
            {isFavorite ? 'Xóa khỏi video yêu thích' : 'Thêm vào video yêu thích'}
          </span>
        </button>
        <button
          type="button"
          onClick={() => {
            onClose();
            onShare();
          }}
          className="flex min-h-[52px] w-full items-center gap-3.5 px-5 py-3 text-left text-sm font-medium transition-colors hover:bg-zinc-50 dark:hover:bg-zinc-800/60"
        >
          <Share2 className="h-5 w-5" />
          <span>Chia sẻ video</span>
        </button>
      </div>
    </SheetShell>
  );
}

export function NotificationsSheet({
  notifications,
  enabled,
  onSelectVideo,
  onClose,
}: {
  notifications: AppNotification[];
  enabled: boolean;
  onSelectVideo: (videoId: string) => void;
  onClose: () => void;
}) {
  return (
    <SheetShell title="Thông báo" onClose={onClose}>
      {!enabled ? (
        <div className="flex flex-col items-center px-6 py-12 text-center">
          <BellOff className="mb-3 h-10 w-10 text-zinc-400" />
          <p className="font-medium">Thông báo đang tạm tắt</p>
          <p className="mt-1 text-sm text-zinc-500 dark:text-zinc-400">
            Bật lại thông báo trong mục Hồ sơ để nhận cập nhật video mới.
          </p>
        </div>
      ) : (
        <div className="divide-y divide-zinc-200 dark:divide-zinc-800">
          {notifications.map((item) => (
            <button
              key={item.id}
              type="button"
              onClick={() => {
                onSelectVideo(item.videoId);
                onClose();
              }}
              className="block w-full px-5 py-3.5 text-left transition-colors hover:bg-zinc-50 dark:hover:bg-zinc-800/60"
            >
              <div className="flex items-center justify-between gap-3">
                <span className="text-sm font-semibold">{item.title}</span>
                <span className="shrink-0 text-xs text-zinc-500 dark:text-zinc-400">
                  {item.timeAgo}
                </span>
              </div>
              <p className="mt-1 text-sm text-zinc-600 dark:text-zinc-300">
                {item.message}
              </p>
            </button>
          ))}
        </div>
      )}
    </SheetShell>
  );
}

export function ShareModal({
  video,
  channel,
  onCopied,
  onClose,
}: {
  video: Video;
  channel?: Channel;
  onCopied: () => void;
  onClose: () => void;
}) {
  const shareUrl = `https://youtube-custom.example/watch?v=${video.id}`;
  const shareText = `${video.title} — ${channel?.name ?? 'YouTube Custom'}`;

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(`${shareText}\n${shareUrl}`);
    } catch {
      // Fallback ignored inside restricted iframes
    }
    onCopied();
    onClose();
  };

  return (
    <SheetShell title="Chia sẻ video" onClose={onClose}>
      <div className="space-y-4 p-5">
        <div className="rounded-xl bg-zinc-100 p-3.5 dark:bg-zinc-900">
          <p className="text-sm font-semibold">{video.title}</p>
          <p className="mt-1 text-xs text-zinc-600 dark:text-zinc-400">
            {channel?.name ?? 'YouTube Custom'} · Android Share Intent (ACTION_SEND)
          </p>
        </div>
        <div className="flex items-center gap-2">
          <input
            type="text"
            readOnly
            value={shareUrl}
            aria-label="Đường dẫn chia sẻ"
            className="min-w-0 flex-1 rounded-xl border border-zinc-200 bg-zinc-50 px-3 py-2.5 font-mono text-xs text-zinc-700 outline-none dark:border-zinc-700 dark:bg-zinc-900 dark:text-zinc-300"
          />
          <button
            type="button"
            onClick={handleCopy}
            className="flex min-h-[42px] shrink-0 items-center gap-2 whitespace-nowrap rounded-xl bg-[#E52D27] px-4 py-2 text-sm font-semibold text-white transition-colors hover:bg-[#C8201B]"
          >
            <Copy className="h-4 w-4" />
            Sao chép
          </button>
        </div>
      </div>
    </SheetShell>
  );
}

export function EditProfileModal({
  user,
  onSave,
  onClose,
}: {
  user: UserProfile;
  onSave: (name: string, email: string) => boolean;
  onClose: () => void;
}) {
  const [name, setName] = useState(user.name);
  const [email, setEmail] = useState(user.email);
  const [error, setError] = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) {
      setError('Vui lòng nhập tên hiển thị.');
      return;
    }
    if (!email.trim().includes('@')) {
      setError('Vui lòng nhập địa chỉ email hợp lệ.');
      return;
    }
    const ok = onSave(name.trim(), email.trim());
    if (ok) onClose();
  };

  return (
    <SheetShell title="Chỉnh sửa hồ sơ" onClose={onClose}>
      <form onSubmit={handleSubmit} className="space-y-4 p-5">
        <div>
          <label className="mb-1.5 block text-sm font-medium">Tên hiển thị</label>
          <input
            type="text"
            value={name}
            onChange={(e) => {
              setName(e.target.value);
              setError('');
            }}
            className="w-full rounded-xl border border-zinc-200 bg-white px-3.5 py-2.5 text-sm outline-none focus:border-[#E52D27] dark:border-zinc-700 dark:bg-zinc-900"
          />
        </div>
        <div>
          <label className="mb-1.5 block text-sm font-medium">Email mẫu</label>
          <input
            type="email"
            value={email}
            onChange={(e) => {
              setEmail(e.target.value);
              setError('');
            }}
            className="w-full rounded-xl border border-zinc-200 bg-white px-3.5 py-2.5 text-sm outline-none focus:border-[#E52D27] dark:border-zinc-700 dark:bg-zinc-900"
          />
        </div>
        {error && <p className="text-sm text-[#E52D27]">{error}</p>}
        <div className="flex justify-end gap-2 pt-2">
          <button
            type="button"
            onClick={onClose}
            className="min-h-[40px] rounded-xl px-4 py-2 text-sm font-medium text-zinc-600 transition-colors hover:bg-zinc-100 dark:text-zinc-300 dark:hover:bg-zinc-800"
          >
            Hủy
          </button>
          <button
            type="submit"
            className="min-h-[40px] rounded-xl bg-[#E52D27] px-5 py-2 text-sm font-semibold text-white transition-colors hover:bg-[#C8201B]"
          >
            Lưu thay đổi
          </button>
        </div>
      </form>
    </SheetShell>
  );
}

export function ConfirmDialog({
  title,
  description,
  confirmLabel,
  onConfirm,
  onClose,
}: {
  title: string;
  description: string;
  confirmLabel: string;
  onConfirm: () => void;
  onClose: () => void;
}) {
  return (
    <SheetShell title={title} onClose={onClose}>
      <div className="space-y-5 p-5">
        <p className="text-sm leading-relaxed text-zinc-600 dark:text-zinc-300">
          {description}
        </p>
        <div className="flex justify-end gap-2">
          <button
            type="button"
            onClick={onClose}
            className="min-h-[40px] rounded-xl px-4 py-2 text-sm font-medium text-zinc-600 transition-colors hover:bg-zinc-100 dark:text-zinc-300 dark:hover:bg-zinc-800"
          >
            Hủy
          </button>
          <button
            type="button"
            onClick={() => {
              onConfirm();
              onClose();
            }}
            className="min-h-[40px] rounded-xl bg-[#E52D27] px-5 py-2 text-sm font-semibold text-white transition-colors hover:bg-[#C8201B]"
          >
            {confirmLabel}
          </button>
        </div>
      </div>
    </SheetShell>
  );
}

export function ProjectDocsModal({ onClose }: { onClose: () => void }) {
  return (
    <SheetShell title="Dự án Android Kotlin & Tài liệu" onClose={onClose}>
      <div className="space-y-5 p-5">
        <div className="rounded-xl bg-zinc-100 p-4 dark:bg-zinc-900">
          <div className="flex items-center gap-2 font-display text-sm font-bold">
            <FolderGit2 className="h-4 w-4 text-[#E52D27]" />
            <span>com.example.youtube_custom</span>
          </div>
          <p className="mt-1.5 text-xs leading-relaxed text-zinc-600 dark:text-zinc-400">
            Toàn bộ mã nguồn Kotlin, Jetpack Compose, Material Design 3, DataStore
            Preferences, Gradle scripts, AndroidManifest.xml, README.md và nhatky.md
            đã được tạo sẵn trong cùng kho lưu trữ này.
          </p>
          <div className="mt-3 rounded-lg bg-zinc-900 px-3 py-2 font-mono text-xs text-zinc-100 dark:bg-black">
            ./gradlew assembleDebug
          </div>
        </div>
        <div className="space-y-3">
          {ANDROID_PROJECT_SUMMARY.map((section) => (
            <div
              key={section.group}
              className="border-b border-zinc-200 pb-3 last:border-b-0 dark:border-zinc-800"
            >
              <h4 className="text-sm font-semibold">{section.group}</h4>
              <p className="mt-1 font-mono text-xs leading-relaxed text-zinc-600 dark:text-zinc-400">
                {section.items.join(' · ')}
              </p>
            </div>
          ))}
        </div>
      </div>
    </SheetShell>
  );
}
