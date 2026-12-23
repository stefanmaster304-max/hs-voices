/* Copyright (C) 2017  Olga Yakovleva <yakovleva.o.v@gmail.com> */

/* This program is free software: you can redistribute it and/or modify */
/* it under the terms of the GNU Lesser General Public License as published by */
/* the Free Software Foundation, either version 2.1 of the License, or */
/* (at your option) any later version. */

/* This program is distributed in the hope that it will be useful, */
/* but WITHOUT ANY WARRANTY; without even the implied warranty of */
/* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the */
/* GNU Lesser General Public License for more details. */

/* You should have received a copy of the GNU Lesser General Public License */
/* along with this program.  If not, see <https://www.gnu.org/licenses/>. */

#include "core/limiter.hpp"

namespace RHVoice
{
  limiter::limiter(double volume_):
    volume(volume_),
    gain_db(0),
    attack_coef(0),
    release_coef(0)
  {
  }

  void limiter::process_sample()
  {
    sample_type s=window.front();
    sample_type peak=*(ordering.rbegin());
    window.pop();
    ordering.erase(ordering.find(std::abs(s)));
    /* HS Voices: peak ceiling only. The earlier RMS compressor plus
       downward expander closed during silence and reopened slowly,
       swallowing quiet consonants and word-initial/final S sounds
       (heard by the user in every voice, including Leticia, only
       inside the app). Gain now stays at 0 dB unless the lookahead
       peak would exceed the ceiling after the volume stage, so the
       voice keeps its natural dynamics and fricatives. */
    double peak_db=amp2db(static_cast<double>(peak)+1e-9);
    double ceiling_db=-1.5-amp2db(volume);
    double target=ceiling_db-peak_db;
    if(target>0.0)
      target=0.0;
    double coef=(target<gain_db)?attack_coef:release_coef;
    gain_db=target+coef*(gain_db-target);
    double out=s*db2amp(gain_db);
    double limit=0.85/volume;
    if(out>limit)
      out=limit;
    else if(out<-limit)
      out=-limit;
    output.push_back(static_cast<sample_type>(out));
}

  void limiter::do_initialize()
  {
    window_size=static_cast<std::size_t>(0.01*sample_rate);
    attack_coef=std::exp(-1.0/(0.002*sample_rate));
    release_coef=std::exp(-1.0/(0.08*sample_rate));
}

  void limiter::on_input()
  {
    sample_type s;
    for(buffer_type::const_iterator it=input.begin();it!=input.end();++it)
      {
        s=*it;
        window.push(s);
        ordering.insert(std::abs(s));
        if(window.size()<window_size)
          continue;
        process_sample();
}
}

  void limiter::on_end_of_input()
  {
    while(!window.empty())
      {
        process_sample();
}
  }
}
