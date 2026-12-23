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
    rms_env(0),
    gain_db(0),
    rms_coef(0),
    attack_coef(0),
    release_coef(0),
    speech_coef(0)
  {
  }

  void limiter::process_sample()
  {
    sample_type s=window.front();
    sample_type peak=*(ordering.rbegin());
    window.pop();
    ordering.erase(ordering.find(std::abs(s)));
    rms_env+=rms_coef*(static_cast<double>(s)*s-rms_env);
    double rms_db=amp2db(std::sqrt(rms_env)+1e-9);
    double peak_db=amp2db(static_cast<double>(peak)+1e-9);
    const double threshold=-28.0;
    const double ratio=3.0;
    double target=(rms_db>threshold)?-(rms_db-threshold)*(1.0-1.0/ratio):0.0;
    /* Makeup only during real speech, faded in above -36 dB RMS, so
       the background micro-noise floor between and around phrases is
       never lifted. Below -42 dB a gentle downward expander pushes
       the floor further down instead. */
    if(rms_db>-36.0)
      {
        double frac=(rms_db+36.0)/12.0;
        if(frac>1.0)
          frac=1.0;
        target+=4.0*frac;
      }
    else if(rms_db<-42.0)
      {
        double cut=(-42.0-rms_db)*0.75;
        if(cut>15.0)
          cut=15.0;
        target-=cut;
      }
    double ceiling_db=-1.5-amp2db(volume);
    if(target>ceiling_db-peak_db)
      target=ceiling_db-peak_db;
    /* Gain rises slowly in general (no pumping), but fast when real
       speech is present, so the expander never eats a phrase onset. */
    double coef=(target<gain_db)?attack_coef:((rms_db>-36.0)?speech_coef:release_coef);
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
    rms_coef=1.0-std::exp(-1.0/(0.02*sample_rate));
    attack_coef=std::exp(-1.0/(0.006*sample_rate));
    release_coef=std::exp(-1.0/(0.4*sample_rate));
    speech_coef=std::exp(-1.0/(0.03*sample_rate));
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
