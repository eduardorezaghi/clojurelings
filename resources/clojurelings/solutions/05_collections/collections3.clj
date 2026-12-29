(ns clojurelings.collections3
  (:require [clojure.set :as set]
            [clojure.test :refer [deftest is]]))

(defn user-names [users]
  (mapv :name users))

(defn privileged? [role]
  (boolean (#{:admin :owner} role)))

(defn missing-roles [required granted]
  (set/difference required granted))

(deftest keywords-and-sets-test
  (is (= ["Ada" "Grace"]
         (user-names [{:name "Ada"} {:name "Grace"}])))
  (is (true? (privileged? :admin)))
  (is (true? (privileged? :owner)))
  (is (false? (privileged? :viewer)))
  (is (= #{:write :deploy}
         (missing-roles #{:read :write :deploy} #{:read :audit}))))
