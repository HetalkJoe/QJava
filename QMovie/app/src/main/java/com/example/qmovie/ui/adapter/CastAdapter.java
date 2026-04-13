package com.example.qmovie.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.example.qmovie.R;
import com.example.qmovie.data.model.CastMember;

public class CastAdapter extends BaseAdapter<CastMember, CastAdapter.CastViewHolder> {

    public CastAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<CastMember> DIFF_CALLBACK = new DiffUtil.ItemCallback<CastMember>() {
        @Override
        public boolean areItemsTheSame(@NonNull CastMember o, @NonNull CastMember n) { return o.getId() == n.getId(); }
        @Override
        public boolean areContentsTheSame(@NonNull CastMember o, @NonNull CastMember n) { return o.getId() == n.getId(); }
    };

    @NonNull
    @Override
    public CastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CastViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cast, parent, false));
    }

    @Override
    protected void onBind(@NonNull CastViewHolder holder, CastMember item, int position) {
        holder.tvName.setText(item.getName());
        holder.tvCharacter.setText(item.getCharacter());
        String url = item.getFullProfileUrl();
        Glide.with(holder.ivAvatar.getContext())
                .load(url)
                .transform(new CircleCrop())
                .placeholder(R.color.divider)
                .error(R.color.divider)
                .into(holder.ivAvatar);
    }

    static class CastViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivAvatar;
        final TextView tvName, tvCharacter;
        CastViewHolder(@NonNull View v) {
            super(v);
            ivAvatar = v.findViewById(R.id.iv_cast_avatar);
            tvName = v.findViewById(R.id.tv_cast_name);
            tvCharacter = v.findViewById(R.id.tv_cast_character);
        }
    }
}
