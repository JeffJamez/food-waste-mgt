package com.example.tupataka.models;
import com.example.tupataka.R;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.List;


public class NotificationAdapter extends BaseAdapter {

    private Context context;
    private List<Notification> notifications;
    private LayoutInflater inflater;

    public NotificationAdapter(Context context, List<Notification> notifications) {
        this.context = context;
        this.notifications = notifications;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return notifications.size();
    }

    @Override
    public Object getItem(int position) {
        return notifications.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_notification, parent, false);
            holder = new ViewHolder();
            holder.iconText = convertView.findViewById(R.id.iconText);
            holder.titleText = convertView.findViewById(R.id.titleText);
            holder.messageText = convertView.findViewById(R.id.messageText);
            holder.timeText = convertView.findViewById(R.id.timeText);
            holder.statusIndicator = convertView.findViewById(R.id.statusIndicator);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Notification notification = notifications.get(position);


        holder.iconText.setText(notification.getIcon());
        holder.titleText.setText(notification.getTitle());
        holder.messageText.setText(notification.getMessage());
        holder.timeText.setText(formatTime(notification.getTimestamp()));


        if (notification.isUnread()) {
            holder.statusIndicator.setVisibility(View.VISIBLE);
            holder.statusIndicator.setText("●");

            holder.titleText.setTextColor(context.getResources().getColor(android.R.color.black));
        } else {
            holder.statusIndicator.setVisibility(View.GONE);
            holder.titleText.setTextColor(context.getResources().getColor(android.R.color.darker_gray));
        }

        return convertView;
    }


    private String formatTime(String timestamp) {
        if (timestamp != null && timestamp.contains(" ")) {
            return timestamp.split(" ")[1];
        }
        return timestamp;
    }


    static class ViewHolder {
        TextView iconText;
        TextView titleText;
        TextView messageText;
        TextView timeText;
        TextView statusIndicator;
    }
}